package com.psychological.pmpkeyobjecttracking.service;

import com.psychological.pmpkeyobjecttracking.domain.po.WeeklyReport;
import com.psychological.pmpkeyobjecttracking.domain.req.AddWeeklyReportRequest;
import com.psychological.pmpkeyobjecttracking.domain.req.UpdateWeeklyReportRequest;
import com.psychological.pmpkeyobjecttracking.domain.vo.WeeklyReportVO;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 周报表 服务类
 * </p>
 *
 * @author huanlingjiekou
 * @since 2026-06-22
 */
public interface IWeeklyReportService extends IService<WeeklyReport> {

    /**
     * 添加周报表
     * @param request 周报表请求
     * @return 周报表ID
     */
    Long addWeeklyReport(AddWeeklyReportRequest request);

    /**
     * 更新周报表（只允许修改指定字段）
     * @param request 更新请求
     */
    void updateWeeklyReport(UpdateWeeklyReportRequest request);

    /**
     * 根据周次ID列表和重点关注附加信息ID查询周报表
     * @param weekIds 周次ID列表（最多10个）
     * @param addInfoId 重点关注附加信息ID
     * @return 周报表VO列表
     */
    List<WeeklyReportVO> queryByWeekIds(List<Long> weekIds, Long addInfoId);
}
