package com.psychological.pmpkeyobjecttracking.controller;


import com.psychological.pmpkeyobjecttracking.domain.vo.StudentEvaluationVO;
import com.psychological.pmpkeyobjecttracking.service.IAdditionalInfoOfKeyFocusService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * <p>
 * 重点关注对象附加信息表 前端控制器
 * </p>
 *
 * @author huanlingjiekou
 * @since 2026-05-19
 */
@RestController
@RequestMapping("/additional-info-of-key-focus")
@RequiredArgsConstructor
public class AdditionalInfoOfKeyFocusController {
    private final IAdditionalInfoOfKeyFocusService additionalInfoOfKeyFocusService;


}
