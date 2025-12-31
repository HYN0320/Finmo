package com.finmobackend.dto.analytics;

public record InsightSummaryResponse(
        double totalAsset,
        double totalProfit,
        double profitRate,
        double krRatio,
        double usRatio,
        double cryptoRatio,
        double top1Concentration,
        int tradeCount3m,
        double volatility3m
) {}