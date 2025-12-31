package com.finmobackend.dto.trade;

public record TradeStatsSummary(
        int totalTrades,
        int buyCount,
        int sellCount,
        double avgPrice,
        double maxQuantity,
        String topSymbol,
        boolean activeTrader
) {}
