package com.psychological.pmpquestionnaire.domain.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class QuestionAnswerDetailDTO {

    private Long ansRecordId;
    private Long quePlanId;
    private String planName;
    private String templateName;
    private BigDecimal score;
    private LocalDateTime submissionTime;
    private List<QuestionWithAnswer> questions;

    @Data
    public static class QuestionWithAnswer {
        private String questionId;
        private String type;
        private String content;
        private List<String> options;
        private Object answer;
    }
}
