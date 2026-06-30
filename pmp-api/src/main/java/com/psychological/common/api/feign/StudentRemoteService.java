package com.psychological.common.api.feign;

import com.psychological.common.api.dto.KeyFocusRequest;
import com.psychological.common.api.dto.StudentInfoDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "pmp-information-management", contextId = "studentRemoteService", path = "/student")
public interface StudentRemoteService {

    @GetMapping("/info/dto")
    StudentInfoDTO getCurrentStudentInfo();

    @GetMapping("/info/dto/{studentNo}")
    StudentInfoDTO getStudentInfoDTO(@PathVariable("studentNo") String studentNo);

    @GetMapping("/info/user/{userId}")
    StudentInfoDTO getStudentInfoByUserId(@PathVariable("userId") Long userId);

    
    @PostMapping("/key-focus/history")
    void updateKeyFocusWithHistory(@RequestBody KeyFocusRequest request);
}
