package com.finmobackend.service;

import com.finmobackend.domain.asset.Asset;
import com.finmobackend.domain.trade.Trade;
import com.finmobackend.dto.trade.TradeProfitSummaryResponse;
import com.finmobackend.dto.trade.TradeStatsSummary;
import com.finmobackend.repository.AssetRepository;
import com.finmobackend.repository.TradeRepository;
import com.finmobackend.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TradeService {

    private final TradeRepository tradeRepository;
    private final AssetRepository assetRepository;
    private final SecurityUtil securityUtil;

    /* -----------------------------------------------
     * (1) 실현/미실현 손익 요약
     * ----------------------------------------------- */
    public TradeProfitSummaryResponse getProfitSummary() {
        Long userId = securityUtil.getLoginUserId();

        List<Trade> trades = tradeRepository.findByUser_UserId(userId);
        List<Asset> assets = assetRepository.findByUser_UserId(userId);

        double realizedProfit = trades.stream()
                .filter(t -> t.getType().equals("SELL"))
                .mapToDouble(t -> (t.getPrice() - t.getAsset().getAvgPrice()) * t.getQuantity())
                .sum();

        double unrealizedProfit = assets.stream()
                .mapToDouble(a -> (a.getCurrentPrice() - a.getAvgPrice()) * a.getQuantity())
                .sum();

        double totalProfit = realizedProfit + unrealizedProfit;

        double totalCost = assets.stream()
                .mapToDouble(a -> a.getAvgPrice() * a.getQuantity())
                .sum();

        double profitRate = totalCost > 0 ? (totalProfit / totalCost) * 100 : 0;
        profitRate = Math.round(profitRate * 100) / 100.0;

        return TradeProfitSummaryResponse.builder()
                .realizedProfit(realizedProfit)
                .unrealizedProfit(unrealizedProfit)
                .totalProfit(totalProfit)
                .profitRate(profitRate)
                .build();
    }



    /* -----------------------------------------------
     * (2) 거래 추가
     * ----------------------------------------------- */
    public Trade addTrade(Long assetId, Trade trade) {
        Long userId = securityUtil.getLoginUserId();

        Asset asset = assetRepository.findById(assetId)
                .orElseThrow(() -> new RuntimeException("자산 없음"));

        if (!asset.getUser().getUserId().equals(userId)) {
            throw new RuntimeException("해당 자산의 소유자가 아님");
        }

        trade.setUser(asset.getUser());
        trade.setAsset(asset);

        if (trade.getType().equals("BUY")) {

            double newQuantity = asset.getQuantity() + trade.getQuantity();
            double newCost = (asset.getQuantity() * asset.getAvgPrice())
                    + (trade.getQuantity() * trade.getPrice());
            double newAvgPrice = newQuantity > 0 ? newCost / newQuantity : 0;

            asset.setQuantity(newQuantity);
            asset.setAvgPrice(newAvgPrice);

        } else if (trade.getType().equals("SELL")) {
            double newQuantity = asset.getQuantity() - trade.getQuantity();
            if (newQuantity < 0) newQuantity = 0;
            asset.setQuantity(newQuantity);
        }

        assetRepository.save(asset);
        return tradeRepository.save(trade);
    }



    /* -----------------------------------------------
     * (3) 특정 자산 거래 목록 조회
     * ----------------------------------------------- */
    public List<Trade> getTrades(Long assetId) {
        Long userId = securityUtil.getLoginUserId();

        Asset asset = assetRepository.findById(assetId)
                .orElseThrow(() -> new RuntimeException("자산 없음"));

        if (!asset.getUser().getUserId().equals(userId)) {
            throw new RuntimeException("해당 자산의 소유자가 아님");
        }

        return tradeRepository.findByAsset_Id(assetId);
    }


    /* -----------------------------------------------
     * (4) AI용: 최근 3개월 거래 통계 (숫자 기반)
     * ----------------------------------------------- */
    public TradeStatsSummary buildTradeStats(Long userId) {

        LocalDateTime threeMonthsAgo = LocalDateTime.now().minusMonths(3);
        List<Trade> trades = tradeRepository.findByUser_UserIdAndTradedAtAfter(userId, threeMonthsAgo);

        if (trades.isEmpty()) {
            return new TradeStatsSummary(
                    0, 0, 0,
                    0, 0,
                    "N/A",
                    false
            );
        }

        int total = trades.size();
        int buyCount = (int) trades.stream().filter(t -> t.getType().equals("BUY")).count();
        int sellCount = total - buyCount;

        double avgPrice = trades.stream()
                .mapToDouble(Trade::getPrice)
                .average().orElse(0);

        double maxQty = trades.stream()
                .mapToDouble(Trade::getQuantity)
                .max().orElse(0);

        // 가장 많이 거래한 종목 찾기
        String topSymbol = trades.stream()
                .collect(java.util.stream.Collectors.groupingBy(
                        t -> t.getAsset().getSymbol(),
                        java.util.stream.Collectors.counting()
                ))
                .entrySet().stream()
                .max(java.util.Map.Entry.comparingByValue())
                .map(java.util.Map.Entry::getKey)
                .orElse("N/A");

        boolean activeTrader = total >= 20;

        return new TradeStatsSummary(
                total,
                buyCount,
                sellCount,
                avgPrice,
                maxQty,
                topSymbol,
                activeTrader
        );
    }

}
