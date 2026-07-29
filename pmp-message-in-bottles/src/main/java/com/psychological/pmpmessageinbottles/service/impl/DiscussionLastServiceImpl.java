package com.psychological.pmpmessageinbottles.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.psychological.pmpmessageinbottles.domain.po.BottleMessage;
import com.psychological.pmpmessageinbottles.domain.po.DiscussionArea;
import com.psychological.pmpmessageinbottles.domain.po.DiscussionLast;
import com.psychological.pmpmessageinbottles.domain.vo.MyReplyVO;
import com.psychological.pmpmessageinbottles.mapper.BottleMessageMapper;
import com.psychological.pmpmessageinbottles.mapper.DiscussionAreaMapper;
import com.psychological.pmpmessageinbottles.mapper.DiscussionLastMapper;
import com.psychological.pmpmessageinbottles.service.IDiscussionLastService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DiscussionLastServiceImpl extends ServiceImpl<DiscussionLastMapper, DiscussionLast> implements IDiscussionLastService {

    private final BottleMessageMapper bottleMessageMapper;
    private final DiscussionAreaMapper discussionAreaMapper;

    @Override
    public void updateLastReply(Long bottleId, Long discussionId) {
        LambdaQueryWrapper<DiscussionLast> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DiscussionLast::getBottleId, bottleId);

        DiscussionLast discussionLast = this.getOne(queryWrapper);
        LocalDateTime now = LocalDateTime.now();

        if (discussionLast == null) {
            discussionLast = new DiscussionLast();
            discussionLast.setBottleId(bottleId);
            discussionLast.setDiscussionId(discussionId);
            
            BottleMessage bottle = bottleMessageMapper.selectById(bottleId);
            if (bottle != null) {
                discussionLast.setSenderUserId(bottle.getSenderUserId());
            }
            
            discussionLast.setCreateTime(now);
            discussionLast.setUpdateTime(now);
            this.save(discussionLast);
        } else {
            discussionLast.setDiscussionId(discussionId);
            discussionLast.setUpdateTime(now);
            this.updateById(discussionLast);
        }

        log.info("更新交流区最后回复记录，瓶子ID={}, 交流ID={}", bottleId, discussionId);
    }

    @Override
    public IPage<MyReplyVO> getMyReplies(Long userId, Page<DiscussionLast> page) {
        List<DiscussionArea> userDiscussions = discussionAreaMapper.selectList(
                new LambdaQueryWrapper<DiscussionArea>()
                        .eq(DiscussionArea::getUserId, userId)
        );

        if (userDiscussions.isEmpty()) {
            return new Page<>(page.getCurrent(), page.getSize(), 0);
        }

        List<Long> bottleIds = userDiscussions.stream()
                .map(DiscussionArea::getBottleId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());

        LambdaQueryWrapper<DiscussionLast> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(DiscussionLast::getBottleId, bottleIds);
        wrapper.orderByDesc(DiscussionLast::getUpdateTime);

        IPage<DiscussionLast> discussionLastPage = this.page(page, wrapper);

        if (discussionLastPage.getRecords().isEmpty()) {
            return new Page<>(page.getCurrent(), page.getSize(), 0);
        }

        List<Long> sortedBottleIds = discussionLastPage.getRecords().stream()
                .map(DiscussionLast::getBottleId)
                .collect(Collectors.toList());

        List<Long> discussionIds = discussionLastPage.getRecords().stream()
                .map(DiscussionLast::getDiscussionId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        Map<Long, BottleMessage> bottleMap = bottleMessageMapper.selectBatchIds(sortedBottleIds).stream()
                .collect(Collectors.toMap(BottleMessage::getId, bottle -> bottle));

        Map<Long, DiscussionArea> discussionMap = discussionAreaMapper.selectBatchIds(discussionIds).stream()
                .collect(Collectors.toMap(DiscussionArea::getId, discussion -> discussion));

        List<MyReplyVO> voList = discussionLastPage.getRecords().stream()
                .map(discussionLast -> {
                    BottleMessage bottle = bottleMap.get(discussionLast.getBottleId());
                    DiscussionArea discussion = discussionMap.get(discussionLast.getDiscussionId());
                    
                    if (bottle == null) {
                        return null;
                    }

                    MyReplyVO vo = new MyReplyVO();
                    vo.setBottleId(bottle.getId());
                    vo.setBottleContent(bottle.getContent());
                    vo.setMoodTag(bottle.getMoodTag());
                    vo.setReplyContent(discussion != null ? discussion.getReplyContent() : null);
                    vo.setCreateTime(bottle.getCreateTime());
                    vo.setUpdateTime(discussionLast.getUpdateTime());
                    return vo;
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        Page<MyReplyVO> resultPage = new Page<>(
                discussionLastPage.getCurrent(),
                discussionLastPage.getSize(),
                discussionLastPage.getTotal()
        );
        resultPage.setRecords(voList);

        return resultPage;
    }
}
