package com.psychological.pmpaianalysis.repository;

import com.psychological.pmpaianalysis.entity.ConversationRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 对话记录仓库
 * 基于 Elasticsearch 的对话记录数据访问层
 */
@Repository
public interface ConversationRecordRepository extends ElasticsearchRepository<ConversationRecord, String> {

    /**
     * 根据用户ID查询对话记录
     */
    List<ConversationRecord> findByUserIdOrderByUpdateTimeDesc(Long userId);

    /**
     * 根据用户ID分页查询对话记录
     */
    Page<ConversationRecord> findByUserIdOrderByUpdateTimeDesc(Long userId, Pageable pageable);

    /**
     * 根据对话ID查询对话记录
     */
    Optional<ConversationRecord> findByConversationId(String conversationId);

    /**
     * 根据用户ID和对话ID查询
     */
    Optional<ConversationRecord> findByUserIdAndConversationId(Long userId, String conversationId);

    /**
     * 根据角色ID查询对话记录
     */
    List<ConversationRecord> findByRoleIdOrderByUpdateTimeDesc(Long roleId);

    /**
     * 根据用户ID删除对话记录
     */
    void deleteByUserId(Long userId);

    /**
     * 根据对话ID删除
     */
    void deleteByConversationId(String conversationId);
}
