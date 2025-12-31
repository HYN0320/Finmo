package com.finmobackend.service;

import com.finmobackend.dto.dashboard.DashboardSummaryResponse;
import com.finmobackend.repository.AssetRepository;
import com.finmobackend.repository.CardPaymentRepository;
import com.finmobackend.repository.ExpenseRepository;
import com.finmobackend.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.YearMonth;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final AssetRepository assetRepository;
    private final ExpenseRepository expenseRepository;
    private final CardPaymentRepository cardPaymentRepository; // 추가
    private final SecurityUtil securityUtil;

    public DashboardSummaryResponse getSummary() {
        Long userId = securityUtil.getLoginUserId();

        var assets = assetRepository.findByUser_UserId(userId);

        double totalAsset = assets.stream()
                .mapToDouble(a -> a.getQuantity() * a.getCurrentPrice())
                .sum();

        double totalCost = assets.stream()
                .mapToDouble(a -> a.getQuantity() * a.getAvgPrice())
                .sum();

        double profit = totalAsset - totalCost;
        double profitRate = (totalCost > 0) ? (profit / totalCost) * 100 : 0;

        // 이번 달 지출
        YearMonth month = YearMonth.now();
        LocalDateTime start = month.atDay(1).atStartOfDay();
        LocalDateTime end = start.plusMonths(1);
        int monthlyExpense = expenseRepository.findByUser_UserIdAndSpentAtBetween(userId, start, end)
                .stream().mapToInt(e -> e.getAmount()).sum();

        // 카드 결제 예정 총합 계산 (오늘 이후)
        long expectedPayment = cardPaymentRepository.sumExpectedAfterNow(userId).orElse(0L);

        return DashboardSummaryResponse.builder()
                .totalAsset(totalAsset)
                .totalProfit(profit)
                .profitRate(Math.round(profitRate * 100) / 100.0)
                .monthlyExpense(monthlyExpense)
                .expectedPayment(expectedPayment)  // ★ 추가!
                .build();
    }
}
