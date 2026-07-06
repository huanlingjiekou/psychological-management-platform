package com.psychological.pmpmessageinbottles.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.psychological.pmpmessageinbottles.domain.po.BottleMessage;
import com.psychological.pmpmessageinbottles.domain.req.ThrowBottleRequest;
import com.psychological.pmpmessageinbottles.domain.vo.BottleMessageDetailVO;
import com.psychological.pmpmessageinbottles.domain.vo.BottleMessageHistoryVO;
import com.psychological.pmpmessageinbottles.domain.vo.BottleMessageVO;
import com.baomidou.mybatisplus.extension.service.IService;

public interface IBottleMessageService extends IService<BottleMessage> {

    BottleMessage throwBottle(ThrowBottleRequest request);

    IPage<BottleMessageHistoryVO> getBottleHistory(Long userId, String status, Page<BottleMessage> page);

    BottleMessageDetailVO getBottleDetail(Long bottleId, Long userId, Long roleId);

    IPage<BottleMessageHistoryVO> getRepliedBottleHistory(Long userId, Long roleId, Page<BottleMessage> page);

    IPage<BottleMessageVO> getBottleByClassId(Long classId, Page<BottleMessage> page);
}