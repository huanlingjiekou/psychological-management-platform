package com.psychological.pmpmessageinbottles.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.psychological.common.api.dto.StudentInfoDTO;
import com.psychological.common.api.feign.StudentRemoteService;
import com.psychological.common.web.util.UserContext;
import com.psychological.pmpmessageinbottles.domain.po.CommitteeMemberConfig;
import com.psychological.pmpmessageinbottles.mapper.CommitteeMemberConfigMapper;
import com.psychological.pmpmessageinbottles.service.ICommitteeMemberConfigService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class CommitteeMemberConfigServiceImpl extends ServiceImpl<CommitteeMemberConfigMapper, CommitteeMemberConfig> implements ICommitteeMemberConfigService {

    private final StudentRemoteService studentRemoteService;

    @Override
    public CommitteeMemberConfig addCommitteeMemberByStudentNo(String studentNo) {
        if (StrUtil.isBlank(studentNo)) {
            throw new IllegalArgumentException("学号不能为空");
        }

        StudentInfoDTO studentInfo = studentRemoteService.getStudentInfoDTO(studentNo);
        if (studentInfo == null || studentInfo.getId() == null) {
            throw new RuntimeException("未找到学号为 " + studentNo + " 的学生信息");
        }

        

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

        Long userId = UserContext.getUserId();

        CommitteeMemberConfig config = this.getOne(
            new LambdaQueryWrapper<CommitteeMemberConfig>()
                .eq(CommitteeMemberConfig::getUserId, userId)
        );

        if (config == null) {
            throw new RuntimeException("该用户不是心理委员");
        }

        config.setStatus(0);
        config.setUpdateTime(LocalDateTime.now());
        this.updateById(config);
        log.info("用户 {} 已取消心理委员职位", userId);

        return config;
    }
}
