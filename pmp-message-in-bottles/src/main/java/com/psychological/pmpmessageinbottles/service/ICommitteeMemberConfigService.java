package com.psychological.pmpmessageinbottles.service;

import com.psychological.pmpmessageinbottles.domain.po.BottleMessage;
import com.psychological.pmpmessageinbottles.domain.po.CommitteeMemberConfig;
import com.baomidou.mybatisplus.extension.service.IService;

public interface ICommitteeMemberConfigService extends IService<CommitteeMemberConfig> {

    CommitteeMemberConfig addCommitteeMemberByStudentNo(String studentNo);

    CommitteeMemberConfig removeCommitteeMemberByStudentNo(String studentNo);

    BottleMessage transferBottleToInstructor(Long bottleId, Long userId, Long roleId);
}