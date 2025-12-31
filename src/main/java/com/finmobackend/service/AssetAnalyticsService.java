package com.finmobackend.service;

import com.finmobackend.domain.asset.Asset;
import com.finmobackend.domain.trade.Trade;
import com.finmobackend.dto.analytics.*;
import com.finmobackend.repository.AssetRepository;
import com.finmobackend.repository.TradeRepository;
import com.finmobackend.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AssetAnalyticsService {

    private final AssetRepository assetRepo;
    private final TradeRepository tradeRepo;
    private final SecurityUtil securityUtil;
    private final Random rand = new Random();

    /* =====================================================
     * 1) 자산 총액 변화 추이 (30일 / 90일)
     * ===================================================== */
    public List<DailyAssetResponse> getDailyHistory(int days) {

        Long userId = securityUtil.getLoginUserId();
        List<Asset> assets = assetRepo.findByUser_UserId(userId);

        List<DailyAssetResponse> history = new ArrayList<>();

        for (int i = days; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);

            double total = assets.stream()
                    .mapToDouble(a ->
                            a.getCurrentPrice() * a.getQuantity()
                                    * (0.98 + rand.nextDouble() * 0.04) // 변동 시뮬레이션
                    )
                    .sum();

            history.add(new DailyAssetResponse(date.toString(), total));
        }

        return history;
    }




    /* =====================================================
     * 2) 종목별 수익률 TOP5 / WORST5
     * ===================================================== */
    public AssetRankingResponse getAssetRanking() {

        Long userId = securityUtil.getLoginUserId();
        List<Asset> assets = assetRepo.findByUser_UserId(userId);

        List<AssetPerformance> list = new ArrayList<>();

        for (Asset a : assets) {
            if (a.getQuantity() <= 0) continue;

            double invested = a.getAvgPrice() * a.getQuantity();
            double current = a.getCurrentPrice() * a.getQuantity();
            double profit = current - invested;

            double rate = invested == 0 ? 0 : (profit / invested) * 100;

            list.add(new AssetPerformance(a.getName(), rate));
        }

        // ★ 스케일링 부분 추가
        double maxAbs = list.stream()
                .mapToDouble(ap -> Math.abs(ap.getProfitRate()))
                .max()
                .orElse(1);

        for (AssetPerformance ap : list) {
            ap.setProfitRate((ap.getProfitRate() / maxAbs) * 100);
            // 100% 기준으로 맞춤
        }

        list.sort(Comparator.comparingDouble(AssetPerformance::getProfitRate).reversed());

        List<AssetPerformance> top5 = list.stream().limit(5).toList();
        List<AssetPerformance> worst5 = list.stream()
                .skip(Math.max(0, list.size() - 5))
                .toList();

        return new AssetRankingResponse(top5, worst5);
    }



    /* =====================================================
     * 3) 투자금 vs 평가금 비교
     * ===================================================== */
    public List<InvestmentAnalysis> getInvestmentComparison() {

        Long userId = securityUtil.getLoginUserId();
        List<Asset> assets = assetRepo.findByUser_UserId(userId);

        List<InvestmentAnalysis> list = new ArrayList<>();

        for (Asset a : assets) {
            if (a.getQuantity() <= 0) continue;

            double invested = a.getAvgPrice() * a.getQuantity();
            double current = a.getCurrentPrice() * a.getQuantity();

            list.add(new InvestmentAnalysis(
                    a.getName(),
                    invested,
                    current
            ));
        }

        return list;
    }
}
