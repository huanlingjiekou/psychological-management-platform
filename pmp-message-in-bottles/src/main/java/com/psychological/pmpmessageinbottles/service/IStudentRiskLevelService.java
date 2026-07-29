package com.psychological.pmpmessageinbottles.service;

public interface IStudentRiskLevelService {

    /**
     * 获取学生风险等级
     * @param studentId 学生ID
     * @return 风险等级，获取不到返回0
     */
    int getStudentRiskLevel(Long studentId);

    /**
     * 升级学生风险等级（有上限）
     * @param studentId 学生ID
     * @param riskScore 本次风险分数
     * @return 升级后的风险等级
     */
    int updateStudentRiskLevel(Long studentId, int riskScore);
}
