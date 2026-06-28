package com.psychological.pmpinformationmanagement.domain.vo;

import com.psychological.common.web.annotation.LongToString;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 周次列表包装VO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "周次列表包装VO")
public class WeekListVO {

    @Schema(description = "周次列表")
    private List<WeekNumberVO> weeks;

    @Schema(description = "默认周ID（当前时间所在周或最后一周）")
    @LongToString
    private Long defaultWeekId;
}