package com.psychological.pmpmessageinbottles.service;

import com.psychological.pmpmessageinbottles.domain.po.DiscussionArea;
import com.psychological.pmpmessageinbottles.domain.req.DiscussionRequest;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface IDiscussionAreaService extends IService<DiscussionArea> {

    DiscussionArea submitDiscussion(DiscussionRequest request, Long userId, Long roleId);

    List<DiscussionArea> getDiscussionsByBottleId(Long bottleId);

    List<DiscussionArea> getDiscussionsByUserId(Long userId);
}
