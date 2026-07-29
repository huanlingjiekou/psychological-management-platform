package com.psychological.pmpaianalysis.vo;

import java.time.LocalDateTime;

/**
 * 对话列表项视图对象
 */
public class ConversationVO {

    private String conversationId;
    private String title;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public ConversationVO() {
    }

    public String getConversationId() {
        return conversationId;
    }

    public void setConversationId(String conversationId) {
        this.conversationId = conversationId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }
}
