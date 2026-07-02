package com.psychological.pmpmessageinbottles.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.psychological.common.api.dto.StudentInfoDTO;
import com.psychological.common.api.feign.StudentRemoteService;
import com.psychological.common.web.enums.RoleEnum;
import com.psychological.common.web.util.UserContext;
import com.psychological.pmpmessageinbottles.domain.po.BottleMessage;
import com.psychological.pmpmessageinbottles.domain.po.BottleReply;
import com.psychological.pmpmessageinbottles.domain.req.ThrowBottleRequest;
import com.psychological.pmpmessageinbottles.domain.vo.BottleMessageDetailVO;
import com.psychological.pmpmessageinbottles.domain.vo.BottleMessageHistoryVO;
import com.psychological.pmpmessageinbottles.domain.vo.BottleReplyVO;
import com.psychological.pmpmessageinbottles.enums.BottleStatusEnum;
import com.psychological.pmpmessageinbottles.enums.RiskLevelEnum;
import com.psychological.pmpmessageinbottles.mapper.BottleMessageMapper;
import com.psychological.pmpmessageinbottles.service.IBottleMessageService;
import com.psychological.pmpmessageinbottles.service.IBottleReplyService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import com.psychological.pmpmessageinbottles.mq.producer.BottleMessageProducer;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class BottleMessageServiceImpl extends ServiceImpl<BottleMessageMapper, BottleMessage> implements IBottleMessageService {

    private final StudentRemoteService studentRemoteService;
    private final BottleMessageProducer bottleMessageProducer;
    private final IBottleReplyService bottleReplyService;

    @Override
    public BottleMessage throwBottle(ThrowBottleRequest request) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new RuntimeException("获取当前用户信息失败");
        }

        String formattedMoodTag = null;
        if (request.getMoodTags() != null && !request.getMoodTags().isEmpty()) {
            formattedMoodTag = request.getMoodTags().stream()
                .filter(StrUtil::isNotBlank)
                .collect(Collectors.joining("-"));
        }

        LocalDateTime now = LocalDateTime.now();
        BottleMessage bottleMessage = new BottleMessage();
        bottleMessage.setSenderUserId(userId);
        bottleMessage.setContent(request.getContent());
        bottleMessage.setMoodTag(formattedMoodTag);
        bottleMessage.setStatus(BottleStatusEnum.PENDING);
        bottleMessage.setRiskLevel(RiskLevelEnum.NORMAL);
        bottleMessage.setCreateTime(now);
        bottleMessage.setUpdateTime(now);

        this.save(bottleMessage);
        log.info("用户 {} 抛送了一个漂流瓶", userId);

        bottleMessageProducer.sendBottleIdForAudit(String.valueOf(bottleMessage.getId()));

        return bottleMessage;
    }

    @Override
    public IPage<BottleMessageHistoryVO> getBottleHistory(Long userId, String status, Page<BottleMessage> page) {
        LambdaQueryWrapper<BottleMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BottleMessage::getSenderUserId, userId);

        if (StrUtil.isNotBlank(status)) {
            List<BottleStatusEnum> statusEnums = parseStatus(status);
            if (!statusEnums.isEmpty()) {
                wrapper.in(BottleMessage::getStatus, statusEnums);
            }
        }

        wrapper.orderByDesc(BottleMessage::getCreateTime);
        IPage<BottleMessage> bottlePage = this.page(page, wrapper);

        return bottlePage.convert(this::convertToHistoryVO);
    }

    private BottleMessageHistoryVO convertToHistoryVO(BottleMessage bottle) {
        BottleMessageHistoryVO vo = new BottleMessageHistoryVO();
        vo.setId(bottle.getId());
        vo.setContent(bottle.getContent());
        vo.setMoodTag(bottle.getMoodTag());

        String statusDesc;
        if (bottle.getStatus() == BottleStatusEnum.TRANSFERRED_TO_INSTRUCTOR) {
            statusDesc = "处理中";
        } else {
            statusDesc = bottle.getStatus().getDesc();
        }
        vo.setStatusDesc(statusDesc);

        vo.setCreateTime(bottle.getCreateTime());
        vo.setUpdateTime(bottle.getUpdateTime());
        return vo;
    }

    private List<BottleStatusEnum> parseStatus(String statusStr) {
        List<BottleStatusEnum> enums = new ArrayList<>();

        if ("待审核".equals(statusStr)) {
            enums.add(BottleStatusEnum.PENDING);
        } else if ("处理中".equals(statusStr)) {
            enums.add(BottleStatusEnum.PROCESSING);
        } else if ("已处理".equals(statusStr)) {
            enums.add(BottleStatusEnum.PROCESSED);
        } else if ("不通过".equals(statusStr)) {
            enums.add(BottleStatusEnum.REJECTED);
        }

        return enums;
    }

    @Override
    public BottleMessageDetailVO getBottleDetail(Long bottleId, Long userId, Long roleId) {
        BottleMessage bottle = this.getById(bottleId);
        if (bottle == null) {
            return null;
        }

        boolean isCounselor = RoleEnum.COUNSELOR.getValue().equals(roleId);
        if (!isCounselor && !bottle.getSenderUserId().equals(userId)) {
            throw new RuntimeException("无权限查看该漂流瓶");
        }

        BottleMessageDetailVO vo = new BottleMessageDetailVO();
        vo.setId(bottle.getId());
        vo.setContent(bottle.getContent());
        vo.setMoodTag(bottle.getMoodTag());

        String statusDesc;
        if (bottle.getStatus() == BottleStatusEnum.TRANSFERRED_TO_INSTRUCTOR) {
            statusDesc = "处理中";
        } else {
            statusDesc = bottle.getStatus().getDesc();
        }
        vo.setStatusDesc(statusDesc);

        vo.setCreateTime(bottle.getCreateTime());

        if (bottle.getStatus() == BottleStatusEnum.PROCESSED) {
            List<BottleReply> replies = bottleReplyService.list(
                    new LambdaQueryWrapper<BottleReply>()
                            .eq(BottleReply::getBottleId, bottleId)
                            .orderByAsc(BottleReply::getCreateTime)
            );
            vo.setReplies(replies.stream().map(reply -> convertToReplyVO(reply, userId)).toList());
        }

        return vo;
    }

    private BottleReplyVO convertToReplyVO(BottleReply reply, Long userId) {
        BottleReplyVO vo = new BottleReplyVO();
        vo.setReplyContent(reply.getReplyContent());
        
        String speaker;
        if (reply.getRespondentId() != null && reply.getRespondentId().equals(userId)) {
            speaker = "本人";
        } else {
            speaker = "对方";
        }
        vo.setSpeaker(speaker);
        
        vo.setIsFollowUp(reply.getIsFollowUp());
        vo.setCreateTime(reply.getCreateTime());
        vo.setUpdateTime(reply.getUpdateTime());
        return vo;
    }

    @Override
    public IPage<BottleMessageHistoryVO> getRepliedBottleHistory(Long userId, Long roleId, Page<BottleMessage> page) {
        LambdaQueryWrapper<BottleMessage> wrapper = new LambdaQueryWrapper<>();

        if (RoleEnum.COUNSELOR.getValue().equals(roleId)) {
            wrapper.eq(BottleMessage::getFinalInstructorId, userId);
        } else if (RoleEnum.STUDENT.getValue().equals(roleId)) {
            wrapper.eq(BottleMessage::getResponderCmId, userId);
        }

        wrapper.orderByDesc(BottleMessage::getUpdateTime);
        IPage<BottleMessage> bottlePage = this.page(page, wrapper);

        return bottlePage.convert(this::convertToHistoryVO);
    }
}