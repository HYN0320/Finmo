package com.finmobackend.controller;

import com.finmobackend.dto.analytics.InsightResponse;
import com.finmobackend.service.InsightService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/insight")
public class InsightController {

    private final InsightService insightService;

    @GetMapping("/full")
    public InsightResponse getInsight() {
        return insightService.generateInsight();
    }
}
