package com.psychological.pmpkeyobjecttracking.service.impl;

import com.psychological.common.api.dto.CurrentSemesterWeekDTO;
import com.psychological.common.api.feign.SemesterRemoteService;
import com.psychological.common.core.exception.BadRequestException;
import com.psychological.pmpkeyobjecttracking.domain.po.WeeklyReport;
import com.psychological.pmpkeyobjecttracking.domain.req.AddWeeklyReportRequest;
import com.psychological.pmpkeyobjecttracking.domain.req.UpdateWeeklyReportRequest;
import com.psychological.pmpkeyobjecttracking.domain.vo.WeeklyReportVO;
import com.psychological.pmpkeyobjecttracking.mapper.WeeklyReportMapper;
import com.psychological.pmpkeyobjecttracking.service.IWeeklyReportService;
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
 * 周报表 服务实现类
 * </p>
 *
 * @author huanlingjiekou
 * @since 2026-06-22
 */
@Service
@RequiredArgsConstructor
public class WeeklyReportServiceImpl extends ServiceImpl<WeeklyReportMapper, WeeklyReport> implements IWeeklyReportService {

    private final SemesterRemoteService semesterRemoteService;

    @Override
    public Long addWeeklyReport(AddWeeklyReportRequest request) {
        // 获取当前日期所在学期周次信息
        CurrentSemesterWeekDTO currentWeekInfo = semesterRemoteService.getCurrentSemesterWeek(LocalDate.now());

        if (currentWeekInfo == null || currentWeekInfo.getWeekId() == null) {
            throw new RuntimeException("无法获取当前学期周次信息");
        }

        // 创建周报表对象
        WeeklyReport weeklyReport = new WeeklyReport();
        weeklyReport.setSemesterWeeksId(currentWeekInfo.getWeekId());
        weeklyReport.setNextStep(request.getNextStep());
        weeklyReport.setWeekScore(request.getWeekScore());
        weeklyReport.setSleepDiet(request.getSleepDiet());
        weeklyReport.setLearningState(request.getLearningState());
        weeklyReport.setOverviewOfRecent(request.getOverviewOfRecent());
        weeklyReport.setInterpersonalRelationships(request.getInterpersonalRelationships());
        weeklyReport.setCrisisSituation(request.getCrisisSituation());
        weeklyReport.setImportantEvents(request.getImportantEvents());
        weeklyReport.setSeekingHelp(request.getSeekingHelp());
        weeklyReport.setAddInfoId(request.getAddInfoId());

        // 保存到数据库
        save(weeklyReport);

        return weeklyReport.getId();
    }

    @Override
    public void updateWeeklyReport(UpdateWeeklyReportRequest request) {
        // 根据ID查询周报表
        WeeklyReport weeklyReport = getById(request.getId());

        if (weeklyReport == null) {
            throw new BadRequestException("周报表不存在");
        }

        // 只允许修改指定字段
        weeklyReport.setNextStep(request.getNextStep());
        weeklyReport.setWeekScore(request.getWeekScore());
        weeklyReport.setSleepDiet(request.getSleepDiet());
        weeklyReport.setLearningState(request.getLearningState());
        weeklyReport.setOverviewOfRecent(request.getOverviewOfRecent());
        weeklyReport.setInterpersonalRelationships(request.getInterpersonalRelationships());
        weeklyReport.setCrisisSituation(request.getCrisisSituation());
        weeklyReport.setImportantEvents(request.getImportantEvents());
        weeklyReport.setSeekingHelp(request.getSeekingHelp());
        weeklyReport.setAddInfoId(request.getAddInfoId());

        // 更新到数据库
        updateById(weeklyReport);
    }

    @Override
    public List<WeeklyReportVO> queryByWeekIds(List<Long> weekIds, Long addInfoId) {
        if (weekIds == null || weekIds.isEmpty()) {
            return Collections.emptyList();
        }

        // 根据周次ID列表和重点关注附加信息ID查询周报表
        LambdaQueryWrapper<WeeklyReport> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(WeeklyReport::getSemesterWeeksId, weekIds);
        queryWrapper.eq(WeeklyReport::getAddInfoId, addInfoId);
        queryWrapper.orderByAsc(WeeklyReport::getSemesterWeeksId);

        List<WeeklyReport> existingReports = list(queryWrapper);

        // 查询今天所在周
        CurrentSemesterWeekDTO currentWeekInfo = semesterRemoteService.getCurrentSemesterWeek(LocalDate.now());
        final Long currentWeekId = (currentWeekInfo != null && currentWeekInfo.getWeekId() != null) 
                ? currentWeekInfo.getWeekId() 
                : null;

        if (currentWeekId != null) {
            // 检查今天所在周是否在查询的周次列表中
            if (weekIds.contains(currentWeekId)) {
                // 检查今天所在周是否已有周报表
                boolean hasCurrentWeekReport = existingReports.stream()
                        .anyMatch(r -> r.getSemesterWeeksId().equals(currentWeekId));

                // 如果今天所在周没有周报表，创建一个空数据
                if (!hasCurrentWeekReport) {
                    WeeklyReport emptyReport = new WeeklyReport();
                    emptyReport.setSemesterWeeksId(currentWeekId);
                    emptyReport.setAddInfoId(addInfoId);
                    emptyReport.setStatus(0); // 状态设置为未填
                    // 其他字段为null

                    save(emptyReport);

                    // 将新创建的空数据添加到结果列表
                    existingReports.add(emptyReport);
                }
            }
        }

        // 转换为VO并返回
        return existingReports.stream()
                .map(po -> convertToVO(po, currentWeekId))
                .collect(Collectors.toList());
    }

    private WeeklyReportVO convertToVO(WeeklyReport po, Long currentWeekId) {
        WeeklyReportVO vo = new WeeklyReportVO();
        vo.setId(po.getId());
        vo.setSemesterWeeksId(po.getSemesterWeeksId());
        vo.setNextStep(po.getNextStep());
        vo.setWeekScore(po.getWeekScore());
        vo.setSleepDiet(po.getSleepDiet());
        vo.setLearningState(po.getLearningState());
        vo.setOverviewOfRecent(po.getOverviewOfRecent());
        vo.setInterpersonalRelationships(po.getInterpersonalRelationships());
        vo.setCrisisSituation(po.getCrisisSituation());
        vo.setImportantEvents(po.getImportantEvents());
        vo.setSeekingHelp(po.getSeekingHelp());
        vo.setAddInfoId(po.getAddInfoId());
        vo.setStatus(po.getStatus());
        
        // 判断是否可修改：当前周且状态为已填（1）时为true
        boolean isCurrentWeek = currentWeekId != null && currentWeekId.equals(po.getSemesterWeeksId());
        boolean isFilled = po.getStatus() != null && po.getStatus() == 1;
        vo.setEditable(isCurrentWeek && isFilled);
        
        return vo;
    }
}
