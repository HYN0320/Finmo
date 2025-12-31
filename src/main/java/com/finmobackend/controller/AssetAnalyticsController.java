package com.finmobackend.controller;

import com.finmobackend.dto.analytics.*;
import com.finmobackend.service.AssetAnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/analytics/assets")
@RequiredArgsConstructor
public class AssetAnalyticsController {

    private final AssetAnalyticsService service;

    // 1) 자산 총액 변화
    @GetMapping("/history")
    public List<DailyAssetResponse> getAssetHistory(
            @RequestParam(defaultValue = "30") int days
    ) {
        return service.getDailyHistory(days);
    }


    // 2) 종목별 수익률 TOP / WORST
    @GetMapping("/ranking")
    public AssetRankingResponse getRanking() {
        return service.getAssetRanking();
    }

    // 3) 투자금 vs 평가금 비교
    @GetMapping("/investment")
    public List<InvestmentAnalysis> getInvestmentAnalysis() {
        return service.getInvestmentComparison();
    }
}
