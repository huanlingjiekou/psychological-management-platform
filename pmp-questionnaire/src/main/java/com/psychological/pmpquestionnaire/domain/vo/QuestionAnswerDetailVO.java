package com.psychological.pmpquestionnaire.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class QuestionAnswerDetailVO {

    private String ansRecordId;
    private String planName;
    private String templateName;
    private BigDecimal score;
    private String submissionTime;
    private List<QuestionWithAnswerVO> questions;

    @Data
    public static class QuestionWithAnswerVO {
        private String questionId;
        private String type;
        private String typeName;
        private String content;
        private List<String> options;
        private String answer;
    }
}
