package com.psychological.pmpkeyobjecttracking.service;

import com.psychological.common.api.dto.AdditionalInfoOfKeyFocusDTO;
import com.psychological.pmpkeyobjecttracking.domain.po.AdditionalInfoOfKeyFocus;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 重点关注对象附加信息表 服务类
 * </p>
 *
 * @author huanlingjiekou
 * @since 2026-06-22
 */
public interface IAdditionalInfoOfKeyFocusService extends IService<AdditionalInfoOfKeyFocus> {

    /**
     * 根据学生ID查询重点关注记录
     *
     * @param studentId 学生ID
     * @return 重点关注记录，如果不存在返回null
     */
    AdditionalInfoOfKeyFocus getByStudentId(Long studentId);

    /**
     * 根据学生ID查询重点关注记录并返回DTO
     *
     * @param studentId 学生ID
     * @return 重点关注记录DTO，如果不存在返回null
     */
    AdditionalInfoOfKeyFocusDTO getByStudentIdWithDTO(Long studentId);
}
