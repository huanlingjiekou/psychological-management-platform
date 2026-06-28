package com.psychological.pmpkeyobjecttracking.service.impl;

import com.psychological.pmpkeyobjecttracking.domain.po.HomeSchoolCommunicationReport;
import com.psychological.pmpkeyobjecttracking.domain.req.UpdateHomeSchoolCommunicationReportRequest;
import com.psychological.pmpkeyobjecttracking.domain.vo.HomeSchoolCommunicationReportVO;
import com.psychological.pmpkeyobjecttracking.mapper.HomeSchoolCommunicationReportMapper;
import com.psychological.pmpkeyobjecttracking.service.IHomeSchoolCommunicationReportService;
import com.psychological.pmpkeyobjecttracking.utils.WeekValidationUtil;
import com.psychological.common.api.dto.SemesterWeeksFullInfoDTO;
import com.psychological.common.core.exception.BadRequestException;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 家校汇报表 服务实现类
 * </p>
 *
 * @author huanlingjiekou
 * @since 2026-06-22
 */
@Service
@RequiredArgsConstructor
public class HomeSchoolCommunicationReportServiceImpl extends ServiceImpl<HomeSchoolCommunicationReportMapper, HomeSchoolCommunicationReport> implements IHomeSchoolCommunicationReportService {

    private final WeekValidationUtil weekValidationUtil;

    @Override
    public HomeSchoolCommunicationReportVO queryByWeekIdsAndAddInfoId(Long startWeekId, Long endWeekId, Long addInfoId) {
        // 验证参数
        if (startWeekId == null || endWeekId == null || addInfoId == null) {
            throw new IllegalArgumentException("参数不能为空");
        }

        // 使用 WeekValidationUtil 校验周次合法性（保留校验逻辑）
        SemesterWeeksFullInfoDTO[] validatedWeeks = weekValidationUtil.validateWeeks(startWeekId, endWeekId);
        if (validatedWeeks == null) {
            throw new IllegalArgumentException("周次校验失败");
        }

        // 校验通过后，查询匹配条件的报告
        LambdaQueryWrapper<HomeSchoolCommunicationReport> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(HomeSchoolCommunicationReport::getAddInfoId, addInfoId);
        queryWrapper.eq(HomeSchoolCommunicationReport::getStartSemesterWeeksId, startWeekId);
        queryWrapper.eq(HomeSchoolCommunicationReport::getEndSemesterWeeksId, endWeekId);
        queryWrapper.orderByDesc(HomeSchoolCommunicationReport::getCreateTime);
        HomeSchoolCommunicationReport po = getOne(queryWrapper);

        // 如果没有找到匹配的报告，检查当前时间是否在周次区间内
        if (po == null) {
            SemesterWeeksFullInfoDTO startWeekInfo = validatedWeeks[0];
            SemesterWeeksFullInfoDTO endWeekInfo = validatedWeeks[1];

            LocalDate now = LocalDate.now();

            // 检查当前时间是否在开始周的开始时间到结束周的结束时间之间
            if (startWeekInfo.getWeekStartDate() != null && endWeekInfo.getWeekEndDate() != null) {
                boolean isInRange = !now.isBefore(startWeekInfo.getWeekStartDate()) 
                        && !now.isAfter(endWeekInfo.getWeekEndDate());

                // 如果当前时间在区间内，创建空数据插入数据库
                if (isInRange) {
                    HomeSchoolCommunicationReport emptyReport = new HomeSchoolCommunicationReport();
                    emptyReport.setStartSemesterWeeksId(startWeekId);
                    emptyReport.setEndSemesterWeeksId(endWeekId);
                    emptyReport.setAddInfoId(addInfoId);
                    emptyReport.setStatus(0); // 状态设置为未填
                    // 其他字段为null

                    save(emptyReport);

                    // 返回新创建的空数据
                    return convertToVO(emptyReport,null);
                }
            }
        }

        return convertToVO(po, validatedWeeks);
    }

    @Override
    public void updateHomeSchoolCommunicationReport(UpdateHomeSchoolCommunicationReportRequest request) {
        HomeSchoolCommunicationReport report = getById(request.getId());
        if (report == null) {
            throw new BadRequestException("家校沟通报告不存在");
        }

        report.setNote(request.getNote());
        report.setCommunicationForm(request.getCommunicationForm());
        report.setCommunicationTime(request.getCommunicationTime());
        report.setRecordOfCommunication(request.getRecordOfCommunication());
        report.setParticipantsInCommunication(request.getParticipantsInCommunication());

        updateById(report);
    }

    private HomeSchoolCommunicationReportVO convertToVO(HomeSchoolCommunicationReport po, SemesterWeeksFullInfoDTO[] validatedWeeks) {
        if (po == null) {
            return null;
        }
        
        HomeSchoolCommunicationReportVO vo = new HomeSchoolCommunicationReportVO();
        vo.setId(po.getId());
        vo.setStartSemesterWeeksId(po.getStartSemesterWeeksId());
        vo.setEndSemesterWeeksId(po.getEndSemesterWeeksId());
        vo.setNote(po.getNote());
        vo.setCommunicationForm(po.getCommunicationForm());
        vo.setCommunicationTime(po.getCommunicationTime());
        vo.setAddInfoId(po.getAddInfoId());
        vo.setRecordOfCommunication(po.getRecordOfCommunication());
        vo.setParticipantsInCommunication(po.getParticipantsInCommunication());
        vo.setCreateTime(po.getCreateTime());
        vo.setUpdateTime(po.getUpdateTime());
        vo.setStatus(po.getStatus());
        
        // 判断是否可修改：当前时间在周次区间内时为true
        boolean isEditable = false;
        if (validatedWeeks != null && validatedWeeks.length == 2) {
            SemesterWeeksFullInfoDTO startWeek = validatedWeeks[0];
            SemesterWeeksFullInfoDTO endWeek = validatedWeeks[1];
            if (startWeek.getWeekStartDate() != null && endWeek.getWeekEndDate() != null) {
                LocalDate now = LocalDate.now();
                isEditable = !now.isBefore(startWeek.getWeekStartDate()) && !now.isAfter(endWeek.getWeekEndDate());
            }
        }
        vo.setEditable(isEditable);
        
        return vo;
    }
}
