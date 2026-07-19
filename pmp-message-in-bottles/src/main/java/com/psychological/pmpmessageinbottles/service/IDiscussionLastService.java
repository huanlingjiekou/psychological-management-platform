package com.psychological.pmpmessageinbottles.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.psychological.pmpmessageinbottles.domain.po.DiscussionLast;
import com.psychological.pmpmessageinbottles.domain.vo.MyReplyVO;
import com.baomidou.mybatisplus.extension.service.IService;

public interface IDiscussionLastService extends IService<DiscussionLast> {

    void updateLastReply(Long bottleId, Long discussionId);

    IPage<MyReplyVO> getMyReplies(Long userId, Page<DiscussionLast> page);
}
