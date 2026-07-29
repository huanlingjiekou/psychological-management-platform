package com.psychological.pmpaianalysis.vo;

import java.time.LocalDateTime;

/**
 * 消息视图对象
 */
public class MessageVO {

    private String id;
    private String role;
    private String content;
    private LocalDateTime timestamp;

    public MessageVO() {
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
}
