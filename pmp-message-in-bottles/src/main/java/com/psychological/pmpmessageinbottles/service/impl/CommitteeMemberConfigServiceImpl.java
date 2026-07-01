package com.psychological.pmpmessageinbottles.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.psychological.common.api.dto.StudentInfoDTO;
import com.psychological.common.api.feign.StudentRemoteService;
import com.psychological.common.web.enums.RoleEnum;
import com.psychological.pmpmessageinbottles.domain.po.BottleMessage;
import com.psychological.pmpmessageinbottles.domain.po.ClassBottleRelation;
import com.psychological.pmpmessageinbottles.domain.po.CommitteeMemberConfig;
import com.psychological.pmpmessageinbottles.enums.BottleStatusEnum;
import com.psychological.pmpmessageinbottles.enums.ClassBottleRelationStatusEnum;
import com.psychological.pmpmessageinbottles.mapper.BottleMessageMapper;
import com.psychological.pmpmessageinbottles.mapper.CommitteeMemberConfigMapper;
import com.psychological.pmpmessageinbottles.service.IClassBottleRelationService;
import com.psychological.pmpmessageinbottles.service.ICommitteeMemberConfigService;
import com.psychological.pmpmessageinbottles.utils.RedisKeyConstants;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class CommitteeMemberConfigServiceImpl extends ServiceImpl<CommitteeMemberConfigMapper, CommitteeMemberConfig> implements ICommitteeMemberConfigService {

    private final StudentRemoteService studentRemoteService;
    private final BottleMessageMapper bottleMessageMapper;
    private final StringRedisTemplate redisTemplate;
    private final IClassBottleRelationService classBottleRelationService;

    @Override
    public CommitteeMemberConfig addCommitteeMemberByStudentNo(String studentNo) {
        if (StrUtil.isBlank(studentNo)) {
            throw new IllegalArgumentException("学号不能为空");
        }

        StudentInfoDTO studentInfo = studentRemoteService.getStudentInfoDTO(studentNo);
        if (studentInfo == null || studentInfo.getUserId() == null) {
            throw new RuntimeException("未找到学号为 " + studentNo + " 的学生信息");
        }

        Long userId = studentInfo.getUserId();
        CommitteeMemberConfig existConfig = this.getOne(
            new LambdaQueryWrapper<CommitteeMemberConfig>()
                .eq(CommitteeMemberConfig::getUserId, userId)
        );

        LocalDateTime now = LocalDateTime.now();
        
        if (existConfig != null) {
            existConfig.setStatus(1);
            existConfig.setUpdateTime(now);
            this.updateById(existConfig);
            log.info("用户 {} 已是心理委员，已恢复在职状态", userId);
            return existConfig;
        }

        CommitteeMemberConfig config = new CommitteeMemberConfig();
        config.setUserId(userId);
        config.setTargetClassCode(studentInfo.getClassName());
        config.setStatus(1);
        config.setJoinTime(now);
        config.setCreateTime(now);
        config.setUpdateTime(now);

        this.save(config);
        log.info("成功添加心理委员配置: userId={}", userId);

        return config;
    }

    @Override
    public CommitteeMemberConfig removeCommitteeMemberByStudentNo(String studentNo) {
        if (StrUtil.isBlank(studentNo)) {
            throw new IllegalArgumentException("学号不能为空");
        }

        StudentInfoDTO studentInfo = studentRemoteService.getStudentInfoDTO(studentNo);
        if (studentInfo == null || studentInfo.getUserId() == null) {
            throw new RuntimeException("未找到学号为 " + studentNo + " 的学生信息");
        }

        Long userId = studentInfo.getUserId();

        CommitteeMemberConfig config = this.getOne(
            new LambdaQueryWrapper<CommitteeMemberConfig>()
                .eq(CommitteeMemberConfig::getUserId, userId)
        );

        if (config == null) {
            throw new RuntimeException("该学号不是心理委员");
        }

        config.setStatus(0);
        config.setUpdateTime(LocalDateTime.now());
        this.updateById(config);
        log.info("学号 {} 已取消心理委员职位, userId={}", studentNo, userId);

        return config;
    }

    @Override
    public BottleMessage transferBottleToInstructor(Long bottleId, Long userId, Long roleId) {
        // 鉴权：只有心理委员可以转交
        if (!RoleEnum.STUDENT.getValue().equals(roleId)) {
            throw new RuntimeException("只有心理委员可以转交漂流瓶给辅导员");
        }

        CommitteeMemberConfig config = this.getOne(
                new LambdaQueryWrapper<CommitteeMemberConfig>()
                        .eq(CommitteeMemberConfig::getUserId, userId)
        );
        if (config == null || config.getStatus() == null || config.getStatus() != 1) {
            throw new RuntimeException("当前用户不是在职心理委员，无权转交");
        }

        // 校验锁（期限内）：必须持有漂流瓶锁
        String lockKey = RedisKeyConstants.BOTTLE_LOCK_PREFIX + bottleId;
        String lockValue = redisTemplate.opsForValue().get(lockKey);
        if (lockValue == null) {
            throw new RuntimeException("漂流瓶已超时或已释放，无法转交");
        }
        if (!lockValue.equals(String.valueOf(userId))) {
            throw new RuntimeException("该漂流瓶不属于当前用户，无法转交");
        }

        BottleMessage bottle = bottleMessageMapper.selectById(bottleId);
        if (bottle == null) {
            throw new RuntimeException("漂流瓶不存在");
        }

        BottleMessage update = new BottleMessage();
        update.setId(bottleId);
        update.setStatus(BottleStatusEnum.TRANSFERRED_TO_INSTRUCTOR);
        update.setResponderCmId(userId);
        update.setFinalInstructorId(null);
        update.setUpdateTime(LocalDateTime.now());
        bottleMessageMapper.updateById(update);

        // 同时创建班级-漂流瓶关联，状态为"待处理(上报)"，便于辅导员按班级查阅
        StudentInfoDTO studentInfo = studentRemoteService.getStudentInfoByUserId(bottle.getSenderUserId());
        Long classId = (studentInfo != null) ? studentInfo.getClassId() : null;
        classBottleRelationService.createRelation(bottleId, classId, bottle.getSenderUserId());

        // 转交流程：释放锁，让辅导员可以重新抽取/认领
        redisTemplate.delete(lockKey);
        log.info("心理委员{}将漂流瓶{}转交辅导员, classId={}", userId, bottleId, classId);

        return bottleMessageMapper.selectById(bottleId);
    }
}
