package com.psychological.pmpmessageinbottles.service.impl;

import cn.hutool.core.util.StrUtil;
import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.json.JsonData;
import com.psychological.pmpmessageinbottles.service.ISensitiveWordAuditService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class SensitiveWordAuditServiceImpl implements ISensitiveWordAuditService {

    private final ElasticsearchClient elasticsearchClient;

    private static final String SENSITIVE_RULES_INDEX = "sensitive_rules";

    @Override
    public boolean isContentQualified(String content) {
        if (StrUtil.isBlank(content)) {
            return true;
        }

        try {
            JsonData document = JsonData.of(Map.of("sensitive_words", content));

            SearchResponse<Object> response = elasticsearchClient.search(s -> s
                .index(SENSITIVE_RULES_INDEX)
                .query(q -> q
                    .percolate(p -> p
                        .field("query")
                        .document(document)
                    )
                )
                .size(100),
                Object.class
            );

            List<Hit<Object>> hits = response.hits().hits();
            int matchCount = hits.size();

            log.info("ES Percolate查询结果: 内容匹配到{}条敏感规则", matchCount);

            return matchCount == 0;

        } catch (IOException e) {
            log.error("ES敏感词审核异常", e);
            return true;
        }
    }
}