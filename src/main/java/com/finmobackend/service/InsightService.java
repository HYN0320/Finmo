package com.finmobackend.service;

import com.finmobackend.ai.DeepSeekClient;
import com.finmobackend.dto.analytics.InsightResponse;
import com.finmobackend.dto.analytics.InsightSummaryResponse;
import com.finmobackend.dto.trade.TradeStatsSummary;
import com.finmobackend.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class InsightService {

    private final DeepSeekClient deepSeekClient;
    private final AssetService assetService;
    private final TradeService tradeService;
    private final SecurityUtil securityUtil;

    public InsightResponse generateInsight() {

        Long userId = securityUtil.getLoginUserId();

        InsightSummaryResponse summary = assetService.buildInsightSummary(userId);
        TradeStatsSummary stats = tradeService.buildTradeStats(userId);

        int riskScore = calculateRiskScore(summary);

        String prompt = """
                당신은 전문 투자 분석가입니다. 아래 데이터를 분석해 JSON만 출력하세요.
                설명 문구를 추가하면 안 됩니다. 오직 JSON 하나만 출력해야 합니다.
                
                portfolio = {
                  "totalAsset": %.2f,
                  "profitRate": %.2f,
                  "krRatio": %.2f,
                  "usRatio": %.2f,
                  "cryptoRatio": %.2f,
                  "top1Concentration": %.2f,
                  "tradeCount3m": %d,
                  "volatility3m": %.2f
                }
                
                trades = {
                  "buyCount": %d,
                  "sellCount": %d,
                  "topSymbol": "%s",
                  "activeTrader": %s
                }
                
                출력 JSON 형식 (절대 변경 금지):
                {
                  "insights": ["...", "...", "...", "...", "..."],
                  "riskScore": 0~100,
                  "riskDescription": "...",
                  "tradeSummary": {
                      "summary": "...",
                      "patterns": ["...", "..."]
                  }
                }
                """.formatted(
                summary.totalAsset(),
                summary.profitRate(),
                summary.krRatio(),
                summary.usRatio(),
                summary.cryptoRatio(),
                summary.top1Concentration(),
                summary.tradeCount3m(),
                summary.volatility3m(),

                stats.buyCount(),
                stats.sellCount(),
                stats.topSymbol(),
                stats.activeTrader()
        );

        // AI 응답
        String json = deepSeekClient.chat(prompt);

        // JSON 파싱 (코드블록 제거는 InsightResponse.fromJson에서 수행됨)
        InsightResponse ai = InsightResponse.fromJson(json);

        // 프론트에서 필요로 하는 meta 생성
        Map<String, Object> meta = Map.of(
                "totalAsset", summary.totalAsset(),
                "profitRate", summary.profitRate(),
                "krRatio", summary.krRatio(),
                "usRatio", summary.usRatio(),
                "cryptoRatio", summary.cryptoRatio()
        );

        // 최종 DTO 조립
        return InsightResponse.builder()
                .insights(ai.insights())
                .riskScore(ai.riskScore())
                .riskDescription(ai.riskDescription())
                .tradeSummary(ai.tradeSummary())
                .meta(meta)
                .build();
    }

    private int calculateRiskScore(InsightSummaryResponse s) {
        double score = 0;

        score += Math.min(30, s.cryptoRatio() * 0.6);
        score += Math.min(20, s.top1Concentration() * 0.4);
        score += Math.min(20, s.tradeCount3m() * 1.2);
        score += Math.min(20, s.volatility3m() * 2);
        score += Math.max(0, Math.min(10, s.profitRate() / 3));

        return (int) Math.round(Math.min(score, 100));
    }
}
