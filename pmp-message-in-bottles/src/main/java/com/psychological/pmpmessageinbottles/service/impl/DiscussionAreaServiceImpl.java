package com.psychological.pmpmessageinbottles.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.psychological.common.web.enums.RoleEnum;
import com.psychological.pmpmessageinbottles.domain.po.BottleMessage;
import com.psychological.pmpmessageinbottles.domain.po.BottleReply;
import com.psychological.pmpmessageinbottles.domain.po.DiscussionArea;
import com.psychological.pmpmessageinbottles.domain.po.CommitteeMemberConfig;
import com.psychological.pmpmessageinbottles.domain.req.DiscussionRequest;
import com.psychological.pmpmessageinbottles.enums.RespondentRoleEnum;
import com.psychological.pmpmessageinbottles.mapper.BottleMessageMapper;
import com.psychological.pmpmessageinbottles.mapper.BottleReplyMapper;
import com.psychological.pmpmessageinbottles.mapper.DiscussionAreaMapper;
import com.psychological.pmpmessageinbottles.service.IDiscussionAreaService;
import com.psychological.pmpmessageinbottles.service.IDiscussionLastService;
import com.psychological.pmpmessageinbottles.service.ICommitteeMemberConfigService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DiscussionAreaServiceImpl extends ServiceImpl<DiscussionAreaMapper, DiscussionArea> implements IDiscussionAreaService {

    private final BottleMessageMapper bottleMessageMapper;
    private final BottleReplyMapper bottleReplyMapper;
    private final ICommitteeMemberConfigService committeeMemberConfigService;
    private final IDiscussionLastService discussionLastService;

    @Override
    public DiscussionArea submitDiscussion(DiscussionRequest request, Long userId, Long roleId) {
        Long bottleId = request.getBottleId();

        BottleMessage bottle = bottleMessageMapper.selectById(bottleId);
        if (bottle == null) {
            throw new RuntimeException("漂流瓶不存在");
        }

        if (!isAuthorized(bottleId, userId, roleId)) {
            throw new RuntimeException("无权限在该交流区发送消息");
        }

        RespondentRoleEnum respondentRole = resolveRespondentRole(roleId, userId);
        if (respondentRole == null) {
            throw new RuntimeException("当前角色无权限发送交流消息");
        }

        DiscussionArea discussion = new DiscussionArea();
        discussion.setUserId(userId);
        discussion.setBottleId(bottleId);
        discussion.setRespondentRole(respondentRole);
        discussion.setReplyContent(request.getReplyContent());
        discussion.setCreateTime(LocalDateTime.now());

        this.save(discussion);
        log.info("用户{}在交流区发送消息，瓶子ID={}, 角色={}", userId, bottleId, respondentRole);

        discussionLastService.updateLastReply(bottleId, discussion.getId());

        return discussion;
    }

    private boolean isAuthorized(Long bottleId, Long userId, Long roleId) {
        if (RoleEnum.COUNSELOR.getValue().equals(roleId)) {
            return true;
        }

        BottleMessage bottle = bottleMessageMapper.selectById(bottleId);
        if (bottle != null && bottle.getSenderUserId() != null && bottle.getSenderUserId().equals(userId)) {
            return true;
        }

        BottleReply reply = bottleReplyMapper.selectOne(
                new LambdaQueryWrapper<BottleReply>()
                        .eq(BottleReply::getBottleId, bottleId)
                        .eq(BottleReply::getRespondentId, userId)
        );
        if (reply != null) {
            return true;
        }

        return false;
    }

    private RespondentRoleEnum resolveRespondentRole(Long roleId, Long userId) {
        if (roleId == null) {
            return null;
        }

        if (RoleEnum.COUNSELOR.getValue().equals(roleId)) {
            return RespondentRoleEnum.INSTRUCTOR;
        }

        if (RoleEnum.STUDENT.getValue().equals(roleId)) {
            CommitteeMemberConfig config = committeeMemberConfigService.getOne(
                    new LambdaQueryWrapper<CommitteeMemberConfig>()
                            .eq(CommitteeMemberConfig::getUserId, userId),
                    false
            );
            if (config != null && config.getStatus() != null && config.getStatus() == 1) {
                return RespondentRoleEnum.COMMITTEE_MEMBER;
            }
            return RespondentRoleEnum.STUDENT;
        }

        return null;
    }

    @Override
    public List<DiscussionArea> getDiscussionsByBottleId(Long bottleId) {
        return this.list(new LambdaQueryWrapper<DiscussionArea>()
                .eq(DiscussionArea::getBottleId, bottleId)
                .orderByAsc(DiscussionArea::getCreateTime));
    }

    @Override
    public List<DiscussionArea> getDiscussionsByUserId(Long userId) {
        return this.list(new LambdaQueryWrapper<DiscussionArea>()
                .eq(DiscussionArea::getUserId, userId)
                .orderByDesc(DiscussionArea::getCreateTime));
    }
}
