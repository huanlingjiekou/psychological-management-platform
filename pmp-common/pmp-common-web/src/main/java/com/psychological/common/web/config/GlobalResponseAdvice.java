package com.psychological.common.web.config;

import ch.qos.logback.core.util.StringUtil;
import cn.hutool.json.JSONUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.psychological.common.core.domain.dto.R;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

import java.util.List;

@ControllerAdvice
public class GlobalResponseAdvice implements ResponseBodyAdvice<Object> {

    /**
     * Feign 请求标识头
     */
    private static final String FEIGN_REQUEST_HEADER = "X-Feign-Request";

    /**
     * Knife4j/Swagger 相关路径前缀
     */
    private static final String[] SWAGGER_PATHS = {
            "/v3/api-docs",
            "/swagger-ui",
            "/swagger-resources",
            "/webjars",
            "/api-docs",
            "/knife4j"
    };

    @Override
    public boolean supports(MethodParameter returnType, Class converterType) {
        return true;
    }

    @Override
    public Object beforeBodyWrite(Object body, MethodParameter returnType, MediaType selectedContentType,
                                  Class<? extends HttpMessageConverter<?>> selectedConverterType,
                                  ServerHttpRequest request, ServerHttpResponse response) {
        // 如果是 Feign 请求，直接返回，不做封装
        List<String> feignHeader = request.getHeaders().get(FEIGN_REQUEST_HEADER);
        if (feignHeader != null && !feignHeader.isEmpty() && "true".equals(feignHeader.get(0))) {
            return body;
        }

        // 如果是 Swagger/Knife4j 相关请求，直接返回，不做封装
        String path = request.getURI().getPath();
        for (String swaggerPath : SWAGGER_PATHS) {
            if (path.startsWith(swaggerPath)) {
                return body;
            }
        }

        if (body instanceof ResponseEntity) {
            return body;
        }
        if (body instanceof String) {
            return JSONUtil.toJsonStr(body);
        }

        if (body instanceof R) {
            return body;
        }

        return R.ok(body);
    }
}
