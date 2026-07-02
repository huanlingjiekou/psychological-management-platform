package com.psychological.pmpmessageinbottles.service;

import com.psychological.pmpmessageinbottles.domain.vo.BottleMessageVO;

public interface IBottlePoolService {

    void addBottleToPool(Long bottleId, int studentRiskLevel);

    Long pollFromKeyPool();

    Long pollFromNormalPool();

    BottleMessageVO drawBottle(Long userId, Long roleId);

    boolean checkAndReturnBottle(String bottleId, String userId);

    void completeAnswer(Long bottleId, Long userId);

    BottleMessageVO getCurrentDrawnBottle(Long userId);
}
