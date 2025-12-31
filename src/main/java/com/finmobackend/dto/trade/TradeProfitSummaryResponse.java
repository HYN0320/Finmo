package com.finmobackend.dto.trade;

import lombok.Builder;

@Builder
public record TradeProfitSummaryResponse(
        Double realizedProfit,
        Double unrealizedProfit,
        Double totalProfit,
        Double profitRate
) {}
