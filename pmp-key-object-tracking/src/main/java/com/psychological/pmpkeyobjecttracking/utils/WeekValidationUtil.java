package com.psychological.pmpkeyobjecttracking.utils;

import com.psychological.common.api.dto.SemesterWeeksFullInfoDTO;
import com.psychological.common.api.feign.SemesterRemoteService;
import com.psychological.common.core.exception.BadRequestException;
import com.psychological.common.core.exception.BizIllegalException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 周次检测工具类
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WeekValidationUtil {

    private final SemesterRemoteService semesterRemoteService;

    /**
     * 检测两个周次是否合法
     * 要求：
     * 1. 两个周次必须在同一个学期
     * 2. 起始周数必须在等差数列 1, 5, 9, 13... 上（首项1，公差4）
     * 3. 结束周数必须在等差数列 4, 8, 12, 16... 上（首项4，公差4），或等于学期总周数
     * 4. 周数差为3（区间4周：如1-4周，5-8周），学期末特例允许差值小于3
     *
     * @param startSemesterWeeksId 起始周次ID
     * @param endSemesterWeeksId   结束周次ID
     * @return 合法返回长度为2的数组，[0]为起始周信息，[1]为结束周信息；校验失败返回null
     */
    public SemesterWeeksFullInfoDTO[] validateWeeks(Long startSemesterWeeksId, Long endSemesterWeeksId) {
        // 参数校验
        if (startSemesterWeeksId == null || endSemesterWeeksId == null) {
            return null;
        }

        // 批量获取两个周次的信息（单次远程调用）
        Map<Long, SemesterWeeksFullInfoDTO> weeksMap = getWeeksMapByIds(Arrays.asList(startSemesterWeeksId, endSemesterWeeksId));

        SemesterWeeksFullInfoDTO startWeek = weeksMap.get(startSemesterWeeksId);
        SemesterWeeksFullInfoDTO endWeek = weeksMap.get(endSemesterWeeksId);

        // 校验周次是否存在
        if (startWeek == null) {
            return null;
        }
        if (endWeek == null) {
            return null;
        }

        // 校验是否在同一学期
        if (!startWeek.getSemesterId().equals(endWeek.getSemesterId())) {
            return null;
        }

        // 获取周数和学期总周数
        Integer startWeekNumber = startWeek.getWeekNumber();
        Integer endWeekNumber = endWeek.getWeekNumber();
        Integer totalWeeks = startWeek.getSemesterTotalWeeks();

        // 校验周数是否有效（从1开始）
        if (startWeekNumber == null || startWeekNumber < 1) {
            return null;
        }
        if (endWeekNumber == null || endWeekNumber < 1) {
            return null;
        }

        // 校验起始周数是否在等差数列 1, 5, 9, 13... 上（首项1，公差4）
        boolean startInSequence = (startWeekNumber - 1) % 4 == 0;
        if (!startInSequence) {
            return null;
        }

        // 校验结束周数是否在等差数列 4, 8, 12, 16... 上（首项4，公差4）
        // 或者结束周数等于学期总周数（特例：学期末不足4周时）
        boolean endInSequence = endWeekNumber % 4 == 0;
        boolean isTotalWeeks = totalWeeks != null && endWeekNumber.equals(totalWeeks);
        if (!endInSequence && !isTotalWeeks) {
            return null;
        }

        // 校验周数差：
        // 1. 正常情况：差值为3（区间4周：如1-4周，5-8周）
        // 2. 特例：结束周是总周数时，允许差值小于3（学期末不足4周）
        int weekDiff = endWeekNumber - startWeekNumber;
        if (weekDiff < 0) {
            return null;
        }
        if (!isTotalWeeks && weekDiff != 3) {
            return null;
        }

        log.info("周次校验通过，startWeekId={}, endWeekId={}, 周数范围: {}~{}", 
                startSemesterWeeksId, endSemesterWeeksId, startWeek.getWeekNumber(), endWeek.getWeekNumber());
        return new SemesterWeeksFullInfoDTO[]{startWeek, endWeek};
    }

    /**
     * 批量获取周次信息（单次远程调用）
     * 通过调用远程服务的 queryByIds 方法获取周次信息
     *
     * @param weekIds 周次ID集合
     * @return 周次ID到周次信息的映射
     */
    private Map<Long, SemesterWeeksFullInfoDTO> getWeeksMapByIds(List<Long> weekIds) {
        List<SemesterWeeksFullInfoDTO> weeksList = semesterRemoteService.queryByIds(weekIds);
        if (weeksList == null || weeksList.isEmpty()) {
            throw new BizIllegalException("未找到指定的周次信息");
        }

        return weeksList.stream()
                .filter(week -> week.getId() != null)
                .collect(Collectors.toMap(SemesterWeeksFullInfoDTO::getId, week -> week));
    }
}
