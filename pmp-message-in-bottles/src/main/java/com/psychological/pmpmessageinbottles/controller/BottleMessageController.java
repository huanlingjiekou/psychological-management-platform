package com.psychological.pmpmessageinbottles.controller;

import com.psychological.pmpmessageinbottles.domain.po.BottleMessage;
import com.psychological.pmpmessageinbottles.domain.req.ThrowBottleRequest;
import com.psychological.pmpmessageinbottles.service.IBottleMessageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "漂流瓶消息管理")
@RestController
@RequestMapping("/bottle-message")
@RequiredArgsConstructor
public class BottleMessageController {

    private final IBottleMessageService bottleMessageService;

    @Operation(summary = "抛送漂流瓶")
    @PostMapping("/throw")
    public BottleMessage throwBottle(@Valid @RequestBody ThrowBottleRequest request) {
        return bottleMessageService.throwBottle(request);
    }
}