package com.psychological.pmpmessageinbottles.service;

public interface IBottlePoolService {

    /**
     * 将漂流瓶放入对应漂流池
     * @param bottleId 漂流瓶ID
     * @param studentRiskLevel 学生风险等级
     */
    void addBottleToPool(Long bottleId, int studentRiskLevel);

    /**
     * 从重点漂流池获取一个瓶子
     * @return 瓶子ID
     */
    Long pollFromKeyPool();

    /**
     * 从普通漂流池获取一个瓶子
     * @return 瓶子ID
     */
    Long pollFromNormalPool();

    /**
     * 心理委员抽取漂流瓶
     * @param counselorStudentId 心理委员学号
     * @return 漂流瓶ID
     */
    Long counselorDrawBottle(String counselorStudentId);

    /**
     * 辅导员抽取漂流瓶（优先重点池，再普通池）
     * @param counselorUserId 辅导员用户ID
     * @return 漂流瓶ID
     */
    Long instructorDrawBottle(Long counselorUserId);

    /**
     * 检查并返回漂流瓶（如果超时未处理则重新入队）
     * @param bottleId 漂流瓶ID
     * @param counselorStudentId 心理委员学号
     * @return true-已处理，false-超时重新入队
     */
    boolean checkAndReturnBottle(String bottleId, String counselorStudentId);

    /**
     * 心理委员完成回答（清除锁定）
     * @param bottleId 漂流瓶ID
     * @param counselorStudentId 心理委员学号
     */
    void counselorCompleteAnswer(Long bottleId, String counselorStudentId);

    /**
     * 辅导员完成处理（清除锁定）
     * @param bottleId 漂流瓶ID
     * @param counselorUserId 辅导员用户ID
     */
    void instructorCompleteAnswer(Long bottleId, Long counselorUserId);
}
