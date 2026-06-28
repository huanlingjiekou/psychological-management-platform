package com.psychological.pmpkeyobjecttracking.service;

import com.psychological.pmpkeyobjecttracking.domain.po.HomeSchoolCommunicationReport;
import com.psychological.pmpkeyobjecttracking.domain.req.UpdateHomeSchoolCommunicationReportRequest;
import com.psychological.pmpkeyobjecttracking.domain.vo.HomeSchoolCommunicationReportVO;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 家校汇报表 服务类
 * </p>
 *
 * @author huanlingjiekou
 * @since 2026-06-22
 */
public interface IHomeSchoolCommunicationReportService extends IService<HomeSchoolCommunicationReport> {

    /**
     * 根据起始周次ID、结束周次ID和重点关注附加信息ID查询家校沟通报告
     * @param startWeekId 起始周次ID
     * @param endWeekId 结束周次ID
     * @param addInfoId 重点关注附加信息ID
     * @return 家校沟通报告VO列表
     */
    HomeSchoolCommunicationReportVO queryByWeekIdsAndAddInfoId(Long startWeekId, Long endWeekId, Long addInfoId);

    /**
     * 更新家校沟通报告
     * @param request 更新请求
     */
    void updateHomeSchoolCommunicationReport(UpdateHomeSchoolCommunicationReportRequest request);
}
