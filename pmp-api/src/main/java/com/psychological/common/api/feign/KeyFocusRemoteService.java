package com.psychological.common.api.feign;

import com.psychological.common.api.dto.AddKeyFocusDTO;
import com.psychological.common.api.dto.AdditionalInfoOfKeyFocusDTO;
import com.psychological.common.api.dto.UpdateKeyFocusInfoDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 重点关注对象远程调用服务
 */
@FeignClient(name = "pmp-key-object-tracking", contextId = "keyFocusRemoteService", path = "/additional-info-of-key-focus")
public interface KeyFocusRemoteService {

    /**
     * 根据学生ID查询重点关注对象附加信息
     * @param studentId 学生ID
     * @return 重点关注对象附加信息DTO
     */
    @GetMapping("/query")
    AdditionalInfoOfKeyFocusDTO getByStudentId(@RequestParam("student_id") Long studentId);

    /**
     * 添加重点关注对象附加信息
     * @param request 添加请求
     */
    @PostMapping
    void addKeyFocus(@RequestBody AddKeyFocusDTO request);

    /**
     * 更新重点关注对象信息
     * @param request 更新请求
     */
    @PutMapping("/info")
    void updateKeyFocusInfo(@RequestBody UpdateKeyFocusInfoDTO request);
}