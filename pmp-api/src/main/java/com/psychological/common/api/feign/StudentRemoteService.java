package com.psychological.common.api.feign;

import com.psychological.common.api.dto.StudentInfoDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "pmp-information-management", path = "/student")
public interface StudentRemoteService {

    @GetMapping("/info/dto")
    StudentInfoDTO getCurrentStudentInfo();

    @GetMapping("/info/dto/{studentNo}")
    StudentInfoDTO getStudentInfoDTO(@PathVariable("studentNo") String studentNo) ;
}
