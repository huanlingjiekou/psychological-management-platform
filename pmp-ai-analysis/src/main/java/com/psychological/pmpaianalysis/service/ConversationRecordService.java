package com.psychological.pmpaianalysis.service;

import com.psychological.pmpaianalysis.entity.ConversationRecord;
import com.psychological.pmpaianalysis.entity.MessageRecord;
import com.psychological.pmpaianalysis.repository.ConversationRecordRepository;
import com.psychological.pmpaianalysis.vo.ConversationVO;
import com.psychological.pmpaianalysis.vo.MessageVO;
import com.psychological.pmpaianalysis.vo.PageResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 对话记录服务
 * 负责对话记录的持久化、上下文加载和滚动查询
 */
@Service
public class ConversationRecordService {

    private static final Logger log = LoggerFactory.getLogger(ConversationRecordService.class);

    /** AI上下文最大消息数（最近N条） */
    public static final int MAX_CONTEXT_MESSAGES = 20;

    private final ConversationRecordRepository conversationRecordRepository;

    public ConversationRecordService(ConversationRecordRepository conversationRecordRepository) {
        this.conversationRecordRepository = conversationRecordRepository;
    }

    // ==================== 对话管理 ====================

    /**
     * 保存用户消息
     */
    public ConversationRecord saveUserMessage(String conversationId, String message, Long userId, Long roleId) {
        ConversationRecord record = getOrCreateConversation(conversationId, userId, roleId);

        MessageRecord userMessage = new MessageRecord("user", message);
        userMessage.setId(UUID.randomUUID().toString());
        record.addMessage(userMessage);

        if (record.getTitle() == null || record.getTitle().isEmpty()) {
            record.setTitle(generateTitle(message));
        }

        return conversationRecordRepository.save(record);
    }

    /**
     * 保存AI回复
     */
    public ConversationRecord saveAssistantMessage(String conversationId, String message, Long userId) {
        ConversationRecord record = conversationRecordRepository
                .findByUserIdAndConversationId(userId, conversationId)
                .orElseThrow(() -> new IllegalArgumentException("对话不存在: " + conversationId));

        MessageRecord assistantMessage = new MessageRecord("assistant", message);
        assistantMessage.setId(UUID.randomUUID().toString());
        record.addMessage(assistantMessage);

        return conversationRecordRepository.save(record);
    }

    /**
     * 获取或创建对话
     */
    private ConversationRecord getOrCreateConversation(String conversationId, Long userId, Long roleId) {
        Optional<ConversationRecord> existing = conversationRecordRepository
                .findByUserIdAndConversationId(userId, conversationId);

        if (existing.isPresent()) {
            return existing.get();
        }

        ConversationRecord record = new ConversationRecord();
        record.setId(UUID.randomUUID().toString());
        record.setConversationId(conversationId);
        record.setUserId(userId);
        record.setRoleId(roleId);
        record.setCreateTime(LocalDateTime.now());
        record.setUpdateTime(LocalDateTime.now());

        return conversationRecordRepository.save(record);
    }

    // ==================== AI 上下文加载 ====================

    /**
     * 加载最近N条消息作为AI上下文（限制长度）
     *
     * @param conversationId 对话ID
     * @param userId         用户ID
     * @return 最近的对话消息列表（最多 MAX_CONTEXT_MESSAGES 条）
     */
    public List<MessageRecord> loadRecentMessagesForContext(String conversationId, Long userId) {
        Optional<ConversationRecord> record = conversationRecordRepository
                .findByUserIdAndConversationId(userId, conversationId);

        if (record.isEmpty()) {
            return List.of();
        }

        List<MessageRecord> messages = record.get().getMessages();
        if (messages == null || messages.isEmpty()) {
            return List.of();
        }

        // 取最近N条消息
        int size = messages.size();
        int fromIndex = Math.max(0, size - MAX_CONTEXT_MESSAGES);
        return new ArrayList<>(messages.subList(fromIndex, size));
    }

    /**
     * 将历史消息构建为上下文文本
     */
    public String buildContextText(List<MessageRecord> messages) {
        if (messages == null || messages.isEmpty()) {
            return "";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("以下是之前的对话历史，请参考这些上下文进行回复：\n\n");

        for (MessageRecord msg : messages) {
            String speaker = "user".equals(msg.getRole()) ? "用户" : "助手";
            sb.append(speaker).append(": ").append(msg.getContent()).append("\n");
        }

        return sb.toString();
    }

    // ==================== 滚动查询 ====================

    /**
     * 滚动查询对话消息（供前端渲染历史交流）
     *
     * @param conversationId 对话ID
     * @param userId         用户ID
     * @param offset         偏移量（从0开始）
     * @param limit          每页数量
     * @return 分页消息列表
     */
    public PageResult<MessageVO> scrollMessages(String conversationId, Long userId, int offset, int limit) {
        Optional<ConversationRecord> record = conversationRecordRepository
                .findByUserIdAndConversationId(userId, conversationId);

        if (record.isEmpty()) {
            return new PageResult<>(List.of(), 0, 0, limit);
        }

        List<MessageRecord> allMessages = record.get().getMessages();
        if (allMessages == null || allMessages.isEmpty()) {
            return new PageResult<>(List.of(), 0, 0, limit);
        }

        int total = allMessages.size();
        int fromIndex = Math.min(offset, total);
        int toIndex = Math.min(offset + limit, total);
        List<MessageRecord> pageMessages = allMessages.subList(fromIndex, toIndex);

        List<MessageVO> voList = pageMessages.stream()
                .map(this::toMessageVO)
                .collect(Collectors.toList());

        int page = limit > 0 ? offset / limit : 0;
        return new PageResult<>(voList, total, page, limit);
    }

    /**
     * 分页查询用户对话列表
     */
    public PageResult<ConversationVO> findUserConversations(Long userId, Pageable pageable) {
        Page<ConversationRecord> page = conversationRecordRepository
                .findByUserIdOrderByUpdateTimeDesc(userId, pageable);

        List<ConversationVO> voList = page.getContent().stream()
                .map(this::toConversationVO)
                .collect(Collectors.toList());

        return new PageResult<>(voList, page.getTotalElements(),
                page.getNumber(), page.getSize());
    }

    /**
     * 查询对话详情（含全部消息）
     */
    public Optional<ConversationRecord> findByConversationId(String conversationId, Long userId) {
        return conversationRecordRepository.findByUserIdAndConversationId(userId, conversationId);
    }

    /**
     * 删除对话
     */
    public void deleteConversation(String conversationId, Long userId) {
        conversationRecordRepository.findByUserIdAndConversationId(userId, conversationId)
                .ifPresent(record -> {
                    conversationRecordRepository.delete(record);
                    log.info("对话已删除: conversationId={}", conversationId);
                });
    }

    // ==================== 转换方法 ====================

    private MessageVO toMessageVO(MessageRecord record) {
        MessageVO vo = new MessageVO();
        vo.setId(record.getId());
        vo.setRole(record.getRole());
        vo.setContent(record.getContent());
        vo.setTimestamp(record.getTimestamp());
        return vo;
    }

    private ConversationVO toConversationVO(ConversationRecord record) {
        ConversationVO vo = new ConversationVO();
        vo.setConversationId(record.getConversationId());
        vo.setTitle(record.getTitle());
        vo.setCreateTime(record.getCreateTime());
        vo.setUpdateTime(record.getUpdateTime());
        return vo;
    }

    /**
     * 生成对话标题
     */
    private String generateTitle(String message) {
        if (message == null || message.trim().isEmpty()) {
            return "新对话";
        }
        String trimmed = message.trim();
        return trimmed.length() > 20 ? trimmed.substring(0, 20) + "..." : trimmed;
    }
}
