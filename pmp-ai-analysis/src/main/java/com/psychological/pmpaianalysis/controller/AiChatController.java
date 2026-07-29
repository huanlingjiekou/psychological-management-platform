package com.psychological.pmpaianalysis.controller;

import com.psychological.pmpaianalysis.service.AiChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * AI 对话控制器
 * 提供流式对话接口，支持与 AI 进行自然语言交互
 */
@Slf4j
@RestController
@RequestMapping("/ai/chat")
@RequiredArgsConstructor
@Tag(name = "AI 对话", description = "AI 智能对话接口")
public class AiChatController {

    private final AiChatService aiChatService;

    /**
     * 流式对话接口
     * 用于与 AI 进行流式对话，AI 可调用工具查询学生信息
     *
     * @param request 对话请求
     * @return SSE 流式响应
     */
    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "流式对话", description = "与 AI 进行流式对话，支持工具调用")
    public Flux<Map<String, Object>> chatStream(@RequestBody ChatRequest request) {
        String conversationId = request.getConversationId();
        if (conversationId == null || conversationId.isEmpty()) {
            conversationId = UUID.randomUUID().toString();
        }

        String finalConversationId = conversationId;
        log.info("AI 流式对话请求: conversationId={}", finalConversationId);

        return aiChatService.chatStream(finalConversationId, request.getMessage())
                .map(content -> {
                    Map<String, Object> result = new HashMap<>();
                    result.put("content", content);
                    result.put("conversationId", finalConversationId);
                    result.put("type", "delta");
                    return result;
                })
                .onComplete(() -> {
                    log.info("AI 流式对话完成: conversationId={}", finalConversationId);
                })
                .doOnError(error -> {
                    log.error("AI 流式对话异常: {}", error.getMessage(), error);
                });
    }

    /**
     * 同步对话接口
     * 用于与 AI 进行同步对话
     *
     * @param request 对话请求
     * @return 对话响应
     */
    @PostMapping("/sync")
    @Operation(summary = "同步对话", description = "与 AI 进行同步对话")
    public Map<String, Object> chatSync(@RequestBody ChatRequest request) {
        String conversationId = request.getConversationId();
        if (conversationId == null || conversationId.isEmpty()) {
            conversationId = UUID.randomUUID().toString();
        }

        log.info("AI 同步对话请求: conversationId={}", conversationId);

        String response = aiChatService.chat(conversationId, request.getMessage());

        Map<String, Object> result = new HashMap<>();
        result.put("content", response);
        result.put("conversationId", conversationId);
        result.put("type", "complete");
        return result;
    }

    /**
     * 清理对话历史
     *
     * @param conversationId 对话ID
     * @return 操作结果
     */
    @DeleteMapping("/conversation/{conversationId}")
    @Operation(summary = "清理对话历史", description = "清理指定对话的历史记录")
    public Map<String, Object> clearConversation(
            @Parameter(description = "对话ID") 
            @PathVariable String conversationId) {
        aiChatService.clearConversation(conversationId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "对话历史已清理");
        return result;
    }

    /**
     * 对话请求 DTO
     */
    @lombok.Data
    public static class ChatRequest {
        @Parameter(description = "对话ID，用于多轮对话关联")
        private String conversationId;
        
        @Parameter(description = "用户消息")
        private String message;
    }
}
