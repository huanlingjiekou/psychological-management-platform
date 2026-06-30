package com.psychological.pmpmessageinbottles.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.psychological.common.api.dto.StudentInfoDTO;
import com.psychological.common.api.feign.StudentRemoteService;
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

        // 1. 通过远程服务获取学生信息
        StudentInfoDTO studentInfo = studentRemoteService.getStudentInfoDTO(studentNo);
        if (studentInfo == null || studentInfo.getId() == null) {
            throw new RuntimeException("未找到学号为 " + studentNo + " 的学生信息");
        }

        // 2. 先验证是否已存在该学生ID的配置
        CommitteeMemberConfig existConfig = this.getOne(
            new LambdaQueryWrapper<CommitteeMemberConfig>()
                .eq(CommitteeMemberConfig::getStudentId, studentInfo.getId())
        );

        LocalDateTime now = LocalDateTime.now();
        
        if (existConfig != null) {
            // 3. 如果已存在（可能是之前离职撤销的），将状态改为在职即可
            existConfig.setStatus(1); // 在职
            existConfig.setUpdateTime(now);
            this.updateById(existConfig);
            log.info("学生 {} 已是心理委员，已恢复在职状态", studentNo);
            return existConfig;
        }

        // 4. 如果不存在，则新建
        CommitteeMemberConfig config = new CommitteeMemberConfig();
        config.setStudentId(studentInfo.getId());
        config.setTargetClassCode(studentInfo.getClassName());
        config.setStatus(1); // 默认在职
        config.setJoinTime(now);
        config.setCreateTime(now);
        config.setUpdateTime(now);

        this.save(config);
        log.info("成功添加心理委员配置: studentNo={}", studentNo);

        return config;
    }

    @Override
    public CommitteeMemberConfig removeCommitteeMemberByStudentNo(String studentNo) {
        if (StrUtil.isBlank(studentNo)) {
            throw new IllegalArgumentException("学号不能为空");
        }

        // 1. 通过远程服务获取学生信息
        StudentInfoDTO studentInfo = studentRemoteService.getStudentInfoDTO(studentNo);
        if (studentInfo == null || studentInfo.getId() == null) {
            throw new RuntimeException("未找到学号为 " + studentNo + " 的学生信息");
        }

        // 2. 查询该学生的配置
        CommitteeMemberConfig config = this.getOne(
            new LambdaQueryWrapper<CommitteeMemberConfig>()
                .eq(CommitteeMemberConfig::getStudentId, studentInfo.getId())
        );

        if (config == null) {
            throw new RuntimeException("该学生不是心理委员");
        }

        // 3. 改为离职状态
        config.setStatus(0); // 离职
        config.setUpdateTime(LocalDateTime.now());
        this.updateById(config);
        log.info("学生 {} 已取消心理委员职位", studentNo);

        return config;
    }
}