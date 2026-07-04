package com.psychological.pmpmessageinbottles.service.impl;

import cn.hutool.core.util.StrUtil;
import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.json.JsonData;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.psychological.pmpmessageinbottles.service.IRiskAssessmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class RiskAssessmentServiceImpl implements IRiskAssessmentService {

    private final ElasticsearchClient elasticsearchClient;
    private final ObjectMapper objectMapper;

    private static final String SENSITIVE_RULES_INDEX = "sensitive_rules";

    @Override
    public int assessRiskScore(String content) {
        if (StrUtil.isBlank(content)) {
            return 0;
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
            int totalScore = 0;

            for (Hit<Object> hit : hits) {
                Object source = hit.source();
                if (source != null) {
                    JsonNode jsonNode = objectMapper.valueToTree(source);
                    JsonNode weightNode = jsonNode.get("weight");
                    if (weightNode != null) {
                        totalScore += weightNode.asInt(0);
                    }
                }
            }

            log.info("风险评估完成: 内容匹配到{}条规则, 总风险分数={}", hits.size(), totalScore);
            return totalScore;

        } catch (IOException e) {
            log.error("ES风险评估异常", e);
            return 0;
        }
    }
}
