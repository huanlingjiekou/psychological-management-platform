package com.psychological.pmpkeyobjecttracking.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.psychological.common.api.dto.StudentInfoDTO;
import com.psychological.common.api.feign.StudentRemoteService;
import com.psychological.common.core.exception.BadRequestException;
import com.psychological.pmpkeyobjecttracking.domain.po.ReportForm;
import com.psychological.pmpkeyobjecttracking.domain.req.SubmitDailyReportRequest;
import com.psychological.pmpkeyobjecttracking.domain.vo.StudentEvaluationVO;
import com.psychological.pmpkeyobjecttracking.mapper.ReportFormMapper;
import com.psychological.pmpkeyobjecttracking.service.IReportFormService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 报告表 服务实现类
 * </p>
 *
 * @author huanlingjiekou
 * @since 2026-05-19
 */
@Service
@RequiredArgsConstructor
public class ReportFormServiceImpl extends ServiceImpl<ReportFormMapper, ReportForm> implements IReportFormService {

    private final StudentRemoteService studentRemoteService;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private static final Map<Integer, String> STATUS_MAP = Map.of(
            0, "优",
            1, "良",
            2, "劣"
    );

    @Override
    public List<StudentEvaluationVO> getStudentEvaluationList(String studentNo, String semester, String week) {
        // 计算该周的日期范围
        LocalDate[] weekDateRange = calculateWeekDateRange(semester, week);
        if (weekDateRange == null) {
            return new ArrayList<>();
        }

        LocalDate startDate = weekDateRange[0];
        LocalDate endDate = weekDateRange[1];
        LocalDate today = LocalDate.now();

        // 查询该周的报告数据
        List<ReportForm> reportForms = lambdaQuery()
                .eq(ReportForm::getStudentNo, studentNo)
                .ge(ReportForm::getReportDate, startDate)
                .le(ReportForm::getReportDate, endDate)
                .orderByAsc(ReportForm::getReportDate)
                .list();

        // 转换为 map 方便查找
        Map<LocalDate, ReportForm> reportFormMap = reportForms.stream()
                .collect(Collectors.toMap(ReportForm::getReportDate, item -> item));

        // 生成一周7天的数据
        List<StudentEvaluationVO> result = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            LocalDate currentDate = startDate.plusDays(i);
            StudentEvaluationVO vo = new StudentEvaluationVO();

            // 拼接星期和日期
            String dayName = getDayName(currentDate);
            String dateStr = currentDate.format(DATE_FORMATTER);
            vo.setDay(dayName + " " + dateStr);

            ReportForm reportForm = reportFormMap.get(currentDate);

            if (reportForm != null) {
                if(reportForm.getReportStatus()==1){
                    vo.setStatus(STATUS_MAP.get(reportForm.getEvaluationStatus()));
                    vo.setDescription(reportForm.getDailyDescription());
                }else {
                    vo.setStatus("缺填");
                    vo.setDescription("缺填");
                }
                vo.setReportStatus(reportForm.getReportStatus());
            } else {
                vo.setStatus("");
                vo.setDescription("");
                vo.setReportStatus(null);
            }

            result.add(vo);
        }

        return result;
    }

    @Override
    public void submitDailyReport(SubmitDailyReportRequest request) {
        String studentNo = request.getStudentNo();
        StudentInfoDTO studentInfoDTO = studentRemoteService.getStudentInfoDTO(studentNo);
        if(studentInfoDTO==null){
            throw new BadRequestException("非法学生");
        }
        ReportForm po = new ReportForm();
        po.setReportStatus(1);
        po.setEvaluationStatus(request.getEvaluationStatus());
        po.setReportDate(LocalDate.now());
        po.setStudentId(studentInfoDTO.getId());
        po.setStudentNo(request.getStudentNo());
        po.setDailyDescription(request.getDescription());
        save(po);
    }

    private LocalDate[] calculateWeekDateRange(String semester, String week) {
        // 解析学期，格式如 "2026-9"
        String[] semesterParts = semester.split("-");
        int year = Integer.parseInt(semesterParts[0]);
        int month = Integer.parseInt(semesterParts[1]);

        // 解析周数，格式如 "第1周"
        int weekNum = Integer.parseInt(week.replace("第", "").replace("周", ""));

        // 确定学期开始日期
        LocalDate semesterStart;
        if (month == 9) {
            // 秋季学期，从9月1日开始
            semesterStart = LocalDate.of(year, 9, 1);
        } else if (month == 3) {
            semesterStart = LocalDate.of(year, 3, 1);
        } else {
            return null;
        }

        // 调整到该周的周一
        LocalDate weekStart = semesterStart
                .plusWeeks(weekNum - 1)
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

        LocalDate weekEnd = weekStart.plusDays(6);

        return new LocalDate[]{weekStart, weekEnd};
    }

    private String getDayName(LocalDate date) {
        DayOfWeek dayOfWeek = date.getDayOfWeek();
        return switch (dayOfWeek) {
            case MONDAY -> "星期一";
            case TUESDAY -> "星期二";
            case WEDNESDAY -> "星期三";
            case THURSDAY -> "星期四";
            case FRIDAY -> "星期五";
            case SATURDAY -> "星期六";
            case SUNDAY -> "星期日";
        };
    }
}
