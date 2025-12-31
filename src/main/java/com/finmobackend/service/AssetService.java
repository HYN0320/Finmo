package com.finmobackend.service;

import com.finmobackend.domain.asset.Asset;
import com.finmobackend.domain.user.User;
import com.finmobackend.dto.analytics.DailyAssetResponse;
import com.finmobackend.dto.analytics.InsightSummaryResponse;
import com.finmobackend.dto.asset.AssetInsightSummary;
import com.finmobackend.dto.asset.AssetTypeSummaryResponse;
import com.finmobackend.repository.AssetRepository;
import com.finmobackend.repository.TradeRepository;
import com.finmobackend.repository.UserRepository;
import com.finmobackend.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AssetService {

    private final AssetRepository assetRepository;
    private final UserRepository userRepository;
    private final SecurityUtil securityUtil;
    private final TradeRepository tradeRepository;

    public List<Asset> getAssets() {
        Long userId = securityUtil.getLoginUserId();
        return assetRepository.findByUser_UserId(userId);
    }

    public Asset addAsset(Asset asset) {
        Long userId = securityUtil.getLoginUserId();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        asset.setUser(user);
        return assetRepository.save(asset);
    }

    public void deleteAsset(Long id) {
        assetRepository.deleteById(id);
    }

    public List<AssetTypeSummaryResponse> getAssetTypeSummary() {
        Long userId = securityUtil.getLoginUserId();
        var assets = assetRepository.findByUser_UserId(userId);

        double totalValue = assets.stream()
                .mapToDouble(a -> a.getQuantity() * a.getCurrentPrice())
                .sum();

        return assets.stream()
                .filter(a -> a.getMarket() != null)
                .collect(Collectors.groupingBy(
                        Asset::getMarket,
                        Collectors.summingDouble(a -> a.getQuantity() * a.getCurrentPrice())
                ))
                .entrySet().stream()
                .map(e -> {
                    double ratio = totalValue > 0 ? (e.getValue() / totalValue) * 100 : 0;
                    return AssetTypeSummaryResponse.builder()
                            .type(e.getKey())
                            .value(e.getValue())
                            .ratio(Math.round(ratio * 100) / 100.0)
                            .build();
                })
                .toList();
    }

    public List<DailyAssetResponse> getMonthlyAssetHistory(Long userId) {

        List<DailyAssetResponse> result = new ArrayList<>();

        // 유저의 모든 자산 조회(거래 포함)
        var assets = assetRepository.findByUser_UserId(userId);

        for (int i = 0; i < 12; i++) {

            YearMonth ym = YearMonth.from(LocalDate.now().minusMonths(i));

            double monthTotalAsset = 0.0;

            for (Asset asset : assets) {

                // 해당 자산의 모든 거래 중 해당 달의 거래만 필터링
                var tradesInMonth = asset.getTrades().stream()
                        .filter(t -> YearMonth.from(t.getTradedAt()).equals(ym))
                        .toList();

                // 보유 수량 계산 (BUY - SELL 누적)
                double monthQty = 0.0;
                double lastTradePrice = asset.getAvgPrice(); // fallback 가격

                for (var t : asset.getTrades()) {
                    if (!t.getTradedAt().isAfter(ym.atEndOfMonth().atTime(23, 59))) {
                        if (t.getType().equals("BUY")) {
                            monthQty += t.getQuantity();
                        } else {
                            monthQty -= t.getQuantity();
                        }
                        lastTradePrice = t.getPrice(); // 마지막 거래 가격 업데이트
                    }
                }

                // 해당 달의 평가 금액 = 보유 수량 × 마지막 가격
                monthTotalAsset += monthQty * lastTradePrice;
            }

            result.add(new DailyAssetResponse(ym.toString(), monthTotalAsset));
        }

        Collections.reverse(result);
        return result;
    }
    public InsightSummaryResponse buildInsightSummary(Long userId) {

        var assets = assetRepository.findByUser_UserId(userId);

        double totalAsset = assets.stream()
                .mapToDouble(a -> a.getCurrentPrice() * a.getQuantity())
                .sum();

        double totalCost = assets.stream()
                .mapToDouble(a -> a.getAvgPrice() * a.getQuantity())
                .sum();

        double totalProfit = totalAsset - totalCost;
        double profitRate = (totalCost > 0) ? (totalProfit / totalCost) * 100 : 0;

        // market 기준 비중 계산
        double krValue = assets.stream().filter(a -> "KR".equals(a.getMarket()))
                .mapToDouble(a -> a.getCurrentPrice() * a.getQuantity()).sum();

        double usValue = assets.stream().filter(a -> "US".equals(a.getMarket()))
                .mapToDouble(a -> a.getCurrentPrice() * a.getQuantity()).sum();

        double cryptoValue = assets.stream().filter(a -> "CRYPTO".equals(a.getMarket()))
                .mapToDouble(a -> a.getCurrentPrice() * a.getQuantity()).sum();

        double krRatio = totalAsset > 0 ? krValue / totalAsset * 100 : 0;
        double usRatio = totalAsset > 0 ? usValue / totalAsset * 100 : 0;
        double cryptoRatio = totalAsset > 0 ? cryptoValue / totalAsset * 100 : 0;

        // 상위 1종목 집중도
        double top1 = assets.stream()
                .mapToDouble(a -> a.getCurrentPrice() * a.getQuantity())
                .max().orElse(0);

        double top1Concentration = totalAsset > 0 ? (top1 / totalAsset) * 100 : 0;

        // 최근 3개월 거래 횟수
        LocalDateTime threeMonthsAgo = LocalDateTime.now().minusMonths(3);
        int tradeCount = tradeRepository.findByUser_UserIdAndTradedAtAfter(userId, threeMonthsAgo).size();

        // 변동성 계산 (단순 종목별 수익률 표준편차)
        double volatility = assets.stream()
                .mapToDouble(a -> {
                    double avg = a.getAvgPrice();
                    double now = a.getCurrentPrice();
                    if (avg <= 0) return 0;
                    return (now - avg) / avg; // 수익률
                })
                .map(r -> r * r)
                .average()
                .orElse(0);

        volatility = Math.sqrt(volatility); // 루트 취함

        return new InsightSummaryResponse(
                totalAsset,
                totalProfit,
                profitRate,
                krRatio,
                usRatio,
                cryptoRatio,
                top1Concentration,
                tradeCount,
                volatility
        );
    }


}
