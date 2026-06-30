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
     * 按角色抽取漂流瓶（辅导员优先重点池）
     * @param userId 用户ID
     * @param isCounselor 是否辅导员
     * @return 漂流瓶ID
     */
    Long drawBottle(Long userId, boolean isCounselor);

    /**
     * 检查并返回漂流瓶（如果超时未处理则重新入队）
     * @param bottleId 漂流瓶ID
     * @param userId 用户ID
     * @return true-已处理，false-超时重新入队
     */
    boolean checkAndReturnBottle(String bottleId, String userId);

    /**
     * 完成回答（清除锁定）
     * @param bottleId 漂流瓶ID
     * @param userId 用户ID
     */
    void completeAnswer(Long bottleId, Long userId);
}
