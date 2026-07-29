package com.psychological.pmpmessageinbottles.service;

public interface ISensitiveWordAuditService {

    /**
     * 审核漂流瓶内容是否合格（使用ES percolate查询）
     * @param content 漂流瓶内容
     * @return true-合格, false-不合格
     */
    boolean isContentQualified(String content);
}