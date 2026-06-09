package com.psychological.pmpkeyobjecttracking.service;

import com.psychological.pmpkeyobjecttracking.domain.po.ReportForm;
import com.psychological.pmpkeyobjecttracking.domain.req.SubmitDailyReportRequest;
import com.psychological.pmpkeyobjecttracking.domain.vo.StudentEvaluationVO;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 报告表 服务类
 * </p>
 *
 * @author huanlingjiekou
 * @since 2026-05-19
 */
public interface IReportFormService extends IService<ReportForm> {

    List<StudentEvaluationVO> getStudentEvaluationList(String studentNo, String semester, String week);

    void submitDailyReport(SubmitDailyReportRequest request);
}
