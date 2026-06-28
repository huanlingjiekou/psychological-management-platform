package com.psychological.common.api.feign;

import com.psychological.common.api.dto.CurrentSemesterWeekDTO;
import com.psychological.common.api.dto.SemesterDTO;
import com.psychological.common.api.dto.SemesterWeeksDTO;
import com.psychological.common.api.dto.SemesterWeeksFullInfoDTO;
import com.psychological.common.api.req.SemesterQueryRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 学期信息远程调用服务
 */
@FeignClient(name = "pmp-information-management", contextId = "semesterRemoteService")
public interface SemesterRemoteService {

    /**
     * 查询学期列表
     * @param request 查询参数
     * @return 学期DTO列表
     */
    @GetMapping("/semester/query")
    List<SemesterDTO> querySemesters(@RequestBody SemesterQueryRequest request);

    /**
     * 获取当前时间点所在的学期和周信息
     * @param datePoint 时间点
     * @return 当前学期周信息DTO
     */
    @GetMapping("/semester/current")
    CurrentSemesterWeekDTO getCurrentSemesterWeek(
            @RequestParam("datePoint") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate datePoint);

    /**
     * 根据学期ID查询周次列表
     * @param semesterId 学期ID
     * @param ascending 是否升序（默认false降序）
     * @return 周次DTO列表
     */
    @GetMapping("/semester-weeks/query")
    List<SemesterWeeksDTO> queryBySemesterId(
            @RequestParam("semesterId") Long semesterId,
            @RequestParam(value = "ascending", required = false, defaultValue = "false") Boolean ascending);

    /**
     * 根据ID集合查询周次列表（包含完整学期信息）
     * @param ids 周次ID集合
     * @return 周次完整信息DTO列表
     */
    @PostMapping("/semester-weeks/query-by-ids")
    List<SemesterWeeksFullInfoDTO> queryByIds(@RequestBody List<Long> ids);

    /**
     * 根据学期ID和周数区间查询周次列表
     * @param semesterId 学期ID
     * @param start 开始周数
     * @param end 结束周数
     * @return 周次DTO列表
     */
    @GetMapping("/semester-weeks/query-by-range")
    List<SemesterWeeksDTO> queryBySemesterIdAndWeekNumberRange(
            @RequestParam("semesterId") Long semesterId,
            @RequestParam("start") Integer start,
            @RequestParam("end") Integer end);

    /**
     * 根据ID集合查询学期信息
     * @param ids 学期ID集合
     * @return 学期DTO列表
     */
    @PostMapping("/semester/query-by-ids")
    List<SemesterDTO> querySemesterByIds(@RequestBody List<Long> ids);
}
