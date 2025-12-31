package com.finmobackend.dto.dashboard;

import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DashboardSummaryResponse {
    private double totalAsset;
    private double totalProfit;
    private double profitRate;
    private int monthlyExpense;
    private long expectedPayment; // ★ 여기도 필수!
}
