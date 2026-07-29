package com.psychological.pmpaianalysis.service;

import com.psychological.pmpaianalysis.entity.MessageRecord;
import com.psychological.pmpaianalysis.tool.StudentInfoTool;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;

/**
 * AI 聊天服务
 * 从 ES 加载限长对话上下文，持久化对话记录到 ES
 */
@Service
public class AiChatService {

    private static final Logger log = LoggerFactory.getLogger(AiChatService.class);

    private final ChatClient.Builder chatClientBuilder;
    private final StudentInfoTool studentInfoTool;
    private final ConversationRecordService conversationRecordService;

    public AiChatService(ChatClient.Builder chatClientBuilder,
                         StudentInfoTool studentInfoTool,
                         ConversationRecordService conversationRecordService) {
        this.chatClientBuilder = chatClientBuilder;
        this.studentInfoTool = studentInfoTool;
        this.conversationRecordService = conversationRecordService;
    }

    /**
     * 流式对话
     * 从 ES 加载最近 N 条消息作为上下文，ES 阻塞操作通过 boundedElastic 异步执行
     */
    public Flux<String> chatStream(String conversationId, String userMessage, Long userId, Long roleId) {
        log.info("AI 流式对话请求: conversationId={}, userId={}", conversationId, userId);

        // 在 boundedElastic 上加载上下文 + 保存用户消息
        return Mono.fromCallable(() -> {
                    // 保存用户消息到ES
                    try {
                        conversationRecordService.saveUserMessage(conversationId, userMessage, userId, roleId);
                    } catch (Exception e) {
                        log.warn("保存用户消息到ES失败: {}", e.getMessage());
                    }
                    // 加载最近N条消息作为AI上下文（含刚保存的用户消息）
                    List<MessageRecord> history = conversationRecordService
                            .loadRecentMessagesForContext(conversationId, userId);
                    return conversationRecordService.buildContextText(history);
                })
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(contextText -> {
                    ChatClient chatClient = buildChatClient(contextText);

                    StringBuilder aiResponseBuilder = new StringBuilder();

                    return chatClient.prompt()
                            .user(userMessage)
                            .stream()
                            .content()
                            .doOnNext(aiResponseBuilder::append)
                            .doOnError(error -> log.error("AI 流式对话异常: {}", error.getMessage(), error))
                            .doOnComplete(() -> {
                                // 在 boundedElastic 上异步保存AI回复
                                String aiResponse = aiResponseBuilder.toString();
                                if (!aiResponse.isEmpty()) {
                                    Mono.fromRunnable(() -> {
                                        try {
                                            conversationRecordService.saveAssistantMessage(
                                                    conversationId, aiResponse, userId);
                                        } catch (Exception e) {
                                            log.warn("保存AI回复到ES失败: {}", e.getMessage());
                                        }
                                    }).subscribeOn(Schedulers.boundedElastic()).subscribe();
                                }
                                log.info("AI 流式对话完成: conversationId={}", conversationId);
                            });
                });
    }

    /**
     * 同步对话
     */
    public String chat(String conversationId, String userMessage, Long userId, Long roleId) {
        log.info("AI 同步对话请求: conversationId={}, userId={}", conversationId, userId);

        // 保存用户消息到ES
        try {
            conversationRecordService.saveUserMessage(conversationId, userMessage, userId, roleId);
        } catch (Exception e) {
            log.warn("保存用户消息到ES失败: {}", e.getMessage());
        }

        // 加载最近N条消息作为AI上下文
        List<MessageRecord> history = conversationRecordService
                .loadRecentMessagesForContext(conversationId, userId);
        String contextText = conversationRecordService.buildContextText(history);

        ChatClient chatClient = buildChatClient(contextText);

        try {
            String response = chatClient.prompt()
                    .user(userMessage)
                    .call()
                    .content();

            // 保存AI回复到ES
            try {
                conversationRecordService.saveAssistantMessage(conversationId, response, userId);
            } catch (Exception e) {
                log.warn("保存AI回复到ES失败: {}", e.getMessage());
            }

            return response;
        } catch (Exception e) {
            log.error("AI 同步对话异常: {}", e.getMessage(), e);
            return "抱歉，AI 服务暂时不可用，请稍后再试。";
        }
    }

    /**
     * 清理对话（删除ES记录）
     */
    public void clearConversation(String conversationId, Long userId) {
        log.info("清理对话: conversationId={}", conversationId);
        conversationRecordService.deleteConversation(conversationId, userId);
    }

    /**
     * 构建带历史上下文和工具的 ChatClient
     */
    private ChatClient buildChatClient(String contextText) {
        ChatClient.Builder builder = chatClientBuilder
                .defaultTools(studentInfoTool);

        // 如果有历史上下文，注入为系统提示
        if (contextText != null && !contextText.isEmpty()) {
            builder = builder.defaultSystem(contextText);
        }

        return builder.build();
    }
}
