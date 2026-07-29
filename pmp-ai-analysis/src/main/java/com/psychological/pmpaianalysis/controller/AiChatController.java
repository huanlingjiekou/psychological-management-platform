package com.psychological.pmpaianalysis.controller;

import com.psychological.common.core.domain.dto.R;
import com.psychological.pmpaianalysis.context.UserContext;
import com.psychological.pmpaianalysis.filter.UserInfoWebFilter;
import com.psychological.pmpaianalysis.service.AiChatService;
import com.psychological.pmpaianalysis.service.ConversationRecordService;
import com.psychological.pmpaianalysis.vo.ConversationVO;
import com.psychological.pmpaianalysis.vo.MessageVO;
import com.psychological.pmpaianalysis.vo.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * AI 对话控制器
 */
@RestController
@RequestMapping("/ai/chat")
@Tag(name = "AI 对话", description = "AI 智能对话接口")
public class AiChatController {

    private static final Logger log = LoggerFactory.getLogger(AiChatController.class);

    private final AiChatService aiChatService;
    private final ConversationRecordService conversationRecordService;

    public AiChatController(AiChatService aiChatService, ConversationRecordService conversationRecordService) {
        this.aiChatService = aiChatService;
        this.conversationRecordService = conversationRecordService;
    }

    // ==================== 对话接口 ====================

    /**
     * 流式对话
     */
    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "流式对话", description = "与 AI 进行流式对话，支持工具调用和历史上下文")
    public Flux<Map<String, Object>> chatStream(@RequestBody ChatRequest request, ServerWebExchange exchange) {
        UserContext user = UserInfoWebFilter.fromExchange(exchange);
        Long userId = user != null ? user.getUserId() : null;
        Long roleId = user != null ? user.getRoleId() : null;

        String conversationId = request.getConversationId();
        if (conversationId == null || conversationId.isEmpty()) {
            conversationId = UUID.randomUUID().toString();
        }

        final String finalConversationId = conversationId;
        log.info("AI 流式对话请求: conversationId={}, userId={}", finalConversationId, userId);

        return aiChatService.chatStream(finalConversationId, request.getMessage(), userId, roleId)
                .map(content -> {
                    Map<String, Object> result = new HashMap<>();
                    result.put("content", content);
                    result.put("conversationId", finalConversationId);
                    result.put("type", "delta");
                    return result;
                })
                .onComplete(() -> log.info("AI 流式对话完成: conversationId={}", finalConversationId))
                .doOnError(error -> log.error("AI 流式对话异常: {}", error.getMessage(), error));
    }

    /**
     * 同步对话
     */
    @PostMapping("/sync")
    @Operation(summary = "同步对话", description = "与 AI 进行同步对话")
    public R<ChatResponse> chatSync(@RequestBody ChatRequest request, ServerWebExchange exchange) {
        UserContext user = UserInfoWebFilter.fromExchange(exchange);
        Long userId = user != null ? user.getUserId() : null;
        Long roleId = user != null ? user.getRoleId() : null;

        String conversationId = request.getConversationId();
        if (conversationId == null || conversationId.isEmpty()) {
            conversationId = UUID.randomUUID().toString();
        }

        log.info("AI 同步对话请求: conversationId={}, userId={}", conversationId, userId);

        String response = aiChatService.chat(conversationId, request.getMessage(), userId, roleId);

        return R.ok(new ChatResponse(conversationId, response));
    }

    // ==================== 对话管理 ====================

    /**
     * 清理对话历史
     */
    @DeleteMapping("/conversation/{conversationId}")
    @Operation(summary = "清理对话历史", description = "清理指定对话的历史记录")
    public R<Void> clearConversation(
            @Parameter(description = "对话ID") @PathVariable String conversationId,
            ServerWebExchange exchange) {
        UserContext user = UserInfoWebFilter.fromExchange(exchange);
        Long userId = user != null ? user.getUserId() : null;

        aiChatService.clearConversation(conversationId, userId);
        return R.ok();
    }

    // ==================== 对话列表查询 ====================

    /**
     * 获取当前用户的对话列表（分页）
     */
    @GetMapping("/conversations")
    @Operation(summary = "获取对话列表", description = "获取当前用户的对话列表")
    public R<PageResult<ConversationVO>> getConversations(
            @Parameter(description = "页码") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") int size,
            ServerWebExchange exchange) {
        UserContext user = UserInfoWebFilter.fromExchange(exchange);
        Long userId = user != null ? user.getUserId() : null;

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "updateTime"));
        PageResult<ConversationVO> result = conversationRecordService.findUserConversations(userId, pageable);
        return R.ok(result);
    }

    // ==================== 滚动式消息查询 ====================

    /**
     * 滚动查询对话消息（供前端渲染用户之前交流了什么）
     */
    @GetMapping("/conversation/{conversationId}/messages")
    @Operation(summary = "滚动查询消息", description = "分页获取指定对话的消息记录，供前端渲染历史交流")
    public R<PageResult<MessageVO>> scrollMessages(
            @Parameter(description = "对话ID") @PathVariable String conversationId,
            @Parameter(description = "偏移量（从0开始）") @RequestParam(defaultValue = "0") int offset,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "20") int limit,
            ServerWebExchange exchange) {
        UserContext user = UserInfoWebFilter.fromExchange(exchange);
        Long userId = user != null ? user.getUserId() : null;

        PageResult<MessageVO> result = conversationRecordService.scrollMessages(conversationId, userId, offset, limit);
        return R.ok(result);
    }

    /**
     * 删除对话
     */
    @DeleteMapping("/conversations/{conversationId}")
    @Operation(summary = "删除对话", description = "删除指定对话及其历史记录")
    public R<Void> deleteConversation(
            @Parameter(description = "对话ID") @PathVariable String conversationId,
            ServerWebExchange exchange) {
        UserContext user = UserInfoWebFilter.fromExchange(exchange);
        Long userId = user != null ? user.getUserId() : null;

        conversationRecordService.deleteConversation(conversationId, userId);
        return R.ok();
    }

    // ==================== DTO ====================

    /**
     * 对话请求
     */
    public static class ChatRequest {
        @Parameter(description = "对话ID")
        private String conversationId;

        @Parameter(description = "用户消息")
        private String message;

        public String getConversationId() {
            return conversationId;
        }

        public void setConversationId(String conversationId) {
            this.conversationId = conversationId;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }
    }

    /**
     * 对话响应
     */
    public static class ChatResponse {
        private final String conversationId;
        private final String content;

        public ChatResponse(String conversationId, String content) {
            this.conversationId = conversationId;
            this.content = content;
        }

        public String getConversationId() {
            return conversationId;
        }

        public String getContent() {
            return content;
        }
    }
}
