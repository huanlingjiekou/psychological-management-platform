package com.psychological.pmpkeyobjecttracking.service.impl;

import com.psychological.common.api.dto.AdditionalInfoOfKeyFocusDTO;
import com.psychological.pmpkeyobjecttracking.domain.po.AdditionalInfoOfKeyFocus;
import com.psychological.pmpkeyobjecttracking.mapper.AdditionalInfoOfKeyFocusMapper;
import com.psychological.pmpkeyobjecttracking.service.IAdditionalInfoOfKeyFocusService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 重点关注对象附加信息表 服务实现类
 * </p>
 *
 * @author huanlingjiekou
 * @since 2026-06-22
 */
@Service
public class AdditionalInfoOfKeyFocusServiceImpl extends ServiceImpl<AdditionalInfoOfKeyFocusMapper, AdditionalInfoOfKeyFocus> implements IAdditionalInfoOfKeyFocusService {

    @Override
    public AdditionalInfoOfKeyFocus getByStudentId(Long studentId) {
        return this.getOne(new LambdaQueryWrapper<AdditionalInfoOfKeyFocus>()
                .eq(AdditionalInfoOfKeyFocus::getStudentId, studentId));
    }

    @Override
    public AdditionalInfoOfKeyFocusDTO getByStudentIdWithDTO(Long studentId) {
        AdditionalInfoOfKeyFocus entity = getByStudentId(studentId);
        if (entity == null) {
            return null;
        }
        return convertToDTO(entity);
    }

    private AdditionalInfoOfKeyFocusDTO convertToDTO(AdditionalInfoOfKeyFocus entity) {
        AdditionalInfoOfKeyFocusDTO dto = new AdditionalInfoOfKeyFocusDTO();
        dto.setId(entity.getId());
        dto.setStudentId(entity.getStudentId());
        dto.setDescription(entity.getDescription());
        dto.setBasicInformation(entity.getBasicInformation());
        dto.setConsultationIntention(entity.getConsultationIntention());
        dto.setAddWeeklyReportingTime(entity.getAddWeeklyReportingTime());
        return dto;
    }
}
