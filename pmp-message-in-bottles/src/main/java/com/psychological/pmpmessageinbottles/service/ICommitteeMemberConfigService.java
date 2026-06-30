package com.psychological.pmpmessageinbottles.service;

import com.psychological.pmpmessageinbottles.domain.po.CommitteeMemberConfig;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 心理委员配置表 服务类
 * </p>
 *
 * @author huanlingjiekou
 * @since 2026-06-29
 */
public interface ICommitteeMemberConfigService extends IService<CommitteeMemberConfig> {

    /**
     * 根据学号添加心理委员配置
     * @param studentNo 学号
     * @return 新增的配置记录
     */
    CommitteeMemberConfig addCommitteeMemberByStudentNo(String studentNo);

    /**
     * 取消心理委员职位（改为离职状态）
     * @param studentNo 学号
     * @return 更新后的配置记录
     */
    CommitteeMemberConfig removeCommitteeMemberByStudentNo(String studentNo);
}