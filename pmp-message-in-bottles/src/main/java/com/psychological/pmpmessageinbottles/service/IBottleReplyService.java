package com.psychological.pmpmessageinbottles.service;

import com.psychological.pmpmessageinbottles.domain.po.BottleReply;
import com.psychological.pmpmessageinbottles.domain.req.BottleFollowUpRequest;
import com.psychological.pmpmessageinbottles.domain.req.BottleReplyRequest;
import com.baomidou.mybatisplus.extension.service.IService;

public interface IBottleReplyService extends IService<BottleReply> {

    BottleReply submitReply(BottleReplyRequest request, Long userId, Long roleId);

    BottleReply studentFollowUp(BottleFollowUpRequest request, Long userId);

    BottleReply committeeMemberFollowUp(BottleFollowUpRequest request, Long userId);
}
