package com.psychological.pmpaianalysis.service;

import com.psychological.pmpaianalysis.tool.StudentInfoTool;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

/**
 * AI 聊天服务封装
 * 基于 Spring AI 实现的 AI 对话服务，支持工具调用
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiChatService {

    private final ChatClient.Builder chatClientBuilder;
    private final StudentInfoTool studentInfoTool;
    
    private final ChatMemory chatMemory = new InMemoryChatMemory();

    /**
     * 构建带对话记忆和工具的 ChatClient
     */
    private ChatClient buildChatClient(String conversationId) {
        return chatClientBuilder
                .defaultAdvisors(
                        MessageChatMemoryAdvisor.builder(chatMemory)
                                .conversationId(conversationId)
                )
                .defaultTools(studentInfoTool)
                .build();
    }

    /**
     * 流式对话
     *
     * @param conversationId 对话ID
     * @param userMessage    用户消息
     * @return 流式响应
     */
    public Flux<String> chatStream(String conversationId, String userMessage) {
        log.info("AI 流式对话请求: conversationId={}, message={}", conversationId, userMessage);

        ChatClient chatClient = buildChatClient(conversationId);

        return chatClient.prompt()
                .user(userMessage)
                .stream()
                .content()
                .doOnError(error -> log.error("AI 流式对话异常: {}", error.getMessage(), error));
    }

    /**
     * 同步对话
     *
     * @param conversationId 对话ID
     * @param userMessage    用户消息
     * @return AI 响应文本
     */
    public String chat(String conversationId, String userMessage) {
        log.info("AI 同步对话请求: conversationId={}, message={}", conversationId, userMessage);

        ChatClient chatClient = buildChatClient(conversationId);

        try {
            return chatClient.prompt()
                    .user(userMessage)
                    .call()
                    .content();
        } catch (Exception e) {
            log.error("AI 同步对话异常: {}", e.getMessage(), e);
            return "抱歉，AI 服务暂时不可用，请稍后再试。";
        }
    }

    /**
     * 清理对话记忆
     *
     * @param conversationId 对话ID
     */
    public void clearConversation(String conversationId) {
        log.info("清理对话记忆: conversationId={}", conversationId);
        chatMemory.clear(conversationId);
    }
}
