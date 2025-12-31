package com.finmobackend.dto.asset;

import lombok.Builder;

@Builder
public record AssetInsightSummary(
        double totalAsset,
        double totalProfit,
        double profitRate,
        double krRatio,
        double usRatio,
        double cryptoRatio,
        double top1Concentration,
        double volatility3m,
        int tradeCount3m
) {}
