package com.psychological.pmpmessageinbottles.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.psychological.common.web.enums.RoleEnum;
import com.psychological.pmpmessageinbottles.domain.po.BottleMessage;
import com.psychological.pmpmessageinbottles.domain.po.BottleReply;
import com.psychological.pmpmessageinbottles.domain.po.CommitteeMemberConfig;
import com.psychological.pmpmessageinbottles.domain.req.BottleFollowUpRequest;
import com.psychological.pmpmessageinbottles.domain.req.BottleReplyRequest;
import com.psychological.pmpmessageinbottles.enums.BottleStatusEnum;
import com.psychological.pmpmessageinbottles.enums.RespondentRoleEnum;
import com.psychological.pmpmessageinbottles.mapper.BottleMessageMapper;
import com.psychological.pmpmessageinbottles.mapper.BottleReplyMapper;
import com.psychological.pmpmessageinbottles.service.IBottlePoolService;
import com.psychological.pmpmessageinbottles.service.IBottleReplyService;
import com.psychological.pmpmessageinbottles.service.ICommitteeMemberConfigService;
import com.psychological.pmpmessageinbottles.utils.RedisKeyConstants;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class BottleReplyServiceImpl extends ServiceImpl<BottleReplyMapper, BottleReply> implements IBottleReplyService {

    private final StringRedisTemplate redisTemplate;
    private final BottleMessageMapper bottleMessageMapper;
    private final IBottlePoolService bottlePoolService;
    private final ICommitteeMemberConfigService committeeMemberConfigService;

    @Override
    public BottleReply submitReply(BottleReplyRequest request, Long userId, Long roleId) {
        Long bottleId = request.getBottleId();
        String lockKey = RedisKeyConstants.BOTTLE_LOCK_PREFIX + bottleId;
        String lockValue = redisTemplate.opsForValue().get(lockKey);

        if (lockValue == null) {
            throw new RuntimeException("漂流瓶已超时或已被其他人获取，请重新抽取");
        }

        if (!lockValue.equals(String.valueOf(userId))) {
            throw new RuntimeException("该漂流瓶不属于当前用户，无法回答");
        }

        RespondentRoleEnum respondentRole = resolveRespondentRole(roleId, userId);
        if (respondentRole == null) {
            throw new RuntimeException("当前角色无权限回答漂流瓶");
        }

        BottleReply reply = new BottleReply();
        reply.setBottleId(bottleId);
        reply.setRespondentId(userId);
        reply.setRespondentRole(respondentRole);
        reply.setReplyContent(request.getReplyContent());
        reply.setIsFollowUp(0);

        LocalDateTime now = LocalDateTime.now();
        reply.setCreateTime(now);
        reply.setUpdateTime(now);

        this.save(reply);
        log.info("用户{}回答漂流瓶{}成功, 角色={}", userId, bottleId, respondentRole);

        // 更新瓶子状态为"已处理"，并根据角色填入对应ID
        BottleMessage bottle = bottleMessageMapper.selectById(bottleId);
        if (bottle != null) {
            BottleMessage update = new BottleMessage();
            update.setId(bottleId);
            update.setStatus(BottleStatusEnum.PROCESSED);

            // 根据角色填入对应的处理人ID，另一方留空
            if (RespondentRoleEnum.COMMITTEE_MEMBER == respondentRole) {
                update.setResponderCmId(userId);
                update.setFinalInstructorId(null);
            } else if (RespondentRoleEnum.INSTRUCTOR == respondentRole) {
                // 若已有心理委员认领，则保留，辅导员ID直接填入
                update.setResponderCmId(bottle.getResponderCmId());
                update.setFinalInstructorId(userId);
            }

            update.setUpdateTime(LocalDateTime.now());
            bottleMessageMapper.updateById(update);
            log.info("漂流瓶{}状态已更新为: 已处理, responderCmId={}, finalInstructorId={}",
                    bottleId, update.getResponderCmId(), update.getFinalInstructorId());
        }

        // 立即删除锁，防止二次回答
        redisTemplate.delete(lockKey);
        log.info("用户{}完成回答，漂流瓶{}已解锁", userId, bottleId);

        return reply;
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
            return null;
        }

        return null;
    }

    @Override
    public BottleReply studentFollowUp(BottleFollowUpRequest request, Long userId) {
        Long bottleId = request.getBottleId();

        BottleMessage bottle = bottleMessageMapper.selectById(bottleId);
        if (bottle == null) {
            throw new RuntimeException("漂流瓶不存在");
        }

        if (!bottle.getSenderUserId().equals(userId)) {
            throw new RuntimeException("无权限对该漂流瓶进行追问");
        }

        BottleReply reply = new BottleReply();
        reply.setBottleId(bottleId);
        reply.setRespondentId(userId);
        reply.setRespondentRole(RespondentRoleEnum.STUDENT);
        reply.setReplyContent(request.getReplyContent());
        reply.setIsFollowUp(1);

        LocalDateTime now = LocalDateTime.now();
        reply.setCreateTime(now);
        reply.setUpdateTime(now);

        this.save(reply);
        log.info("用户{}对漂流瓶{}进行追问, 角色=学生", userId, bottleId);

        return reply;
    }

    @Override
    public BottleReply committeeMemberFollowUp(BottleFollowUpRequest request, Long userId) {
        Long bottleId = request.getBottleId();

        BottleReply existingReply = this.getOne(
                new LambdaQueryWrapper<BottleReply>()
                        .eq(BottleReply::getBottleId, bottleId)
                        .eq(BottleReply::getRespondentId, userId),
                false
        );

        if (existingReply == null) {
            throw new RuntimeException("无权限对该漂流瓶进行追问");
        }

        BottleReply reply = new BottleReply();
        reply.setBottleId(bottleId);
        reply.setRespondentId(userId);
        reply.setRespondentRole(RespondentRoleEnum.COMMITTEE_MEMBER);
        reply.setReplyContent(request.getReplyContent());
        reply.setIsFollowUp(1);

        LocalDateTime now = LocalDateTime.now();
        reply.setCreateTime(now);
        reply.setUpdateTime(now);

        this.save(reply);
        log.info("心理委员{}对漂流瓶{}进行追问", userId, bottleId);

        return reply;
    }
}

