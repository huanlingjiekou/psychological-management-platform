package com.psychological.pmpaianalysis.entity;

import org.springframework.data.elasticsearch.annotations.DateFormat;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.time.LocalDateTime;

/**
 * 消息记录
 * 作为嵌套文档存储在对话记录中
 */
public class MessageRecord {

    @Field(type = FieldType.Keyword)
    private String id;

    @Field(type = FieldType.Keyword)
    private String role; // user, assistant, system

    @Field(type = FieldType.Text, analyzer = "ik_max_word", searchAnalyzer = "ik_smart")
    private String content;

    @Field(type = FieldType.Date, format = DateFormat.date_hour_minute_second)
    private LocalDateTime timestamp;

    @Field(type = FieldType.Boolean)
    private Boolean isToolCall;

    @Field(type = FieldType.Text)
    private String toolCallInfo;

    public MessageRecord() {
        this.timestamp = LocalDateTime.now();
        this.isToolCall = false;
    }

    public MessageRecord(String role, String content) {
        this();
        this.role = role;
        this.content = content;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public Boolean getIsToolCall() {
        return isToolCall;
    }

    public void setIsToolCall(Boolean isToolCall) {
        this.isToolCall = isToolCall;
    }

    public String getToolCallInfo() {
        return toolCallInfo;
    }

    public void setToolCallInfo(String toolCallInfo) {
        this.toolCallInfo = toolCallInfo;
    }
}
