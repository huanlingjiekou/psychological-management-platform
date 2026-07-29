package com.psychological.pmpmessageinbottles.service;

public interface IRiskAssessmentService {

    /**
     * 评估内容风险分数
     * @param content 内容
     * @return 风险分数
     */
    int assessRiskScore(String content);
}
