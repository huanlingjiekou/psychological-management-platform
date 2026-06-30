package com.psychological.pmpmessageinbottles.service;

import com.psychological.pmpmessageinbottles.domain.po.BottleMessage;
import com.psychological.pmpmessageinbottles.domain.req.ThrowBottleRequest;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 漂流瓶消息主表 服务类
 * </p>
 *
 * @author huanlingjiekou
 * @since 2026-06-29
 */
public interface IBottleMessageService extends IService<BottleMessage> {

    /**
     * 抛送漂流瓶
     * @param request 漂流瓶请求
     * @return 漂流瓶消息
     */
    BottleMessage throwBottle(ThrowBottleRequest request);
}