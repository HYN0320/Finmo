package com.finmobackend.service.finance;

import com.finmobackend.service.finance.MarketDataService;
import com.finmobackend.service.finance.FxService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.json.JSONObject;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class MarketRankingService {

    private final MarketDataService marketDataService;
    private final FxService fxService;




    /**
     * 미국 시총 TOP30
     */
    public void syncUsTop30() {
        try {
            String[] topSymbols = {
                    "AAPL", "MSFT", "GOOGL", "AMZN", "NVDA", "META", "TSLA",
                    "BRK-B", "LLY", "AVGO", "JPM", "V", "WMT", "JNJ", "XOM",
                    "PG", "MA", "HD", "COST", "BAC", "NFLX", "CRM", "DIS",
                    "MCD", "PFE", "ADBE", "KO", "TM", "PEP", "CSCO"
            };

            Double usdKrw = fxService.getUsdKrwRate();

            for (String symbol : topSymbols) {
                try {
                    String url = "https://query1.finance.yahoo.com/v8/finance/chart/" +
                            symbol + "?range=1d&interval=1d";

                    String response = Jsoup.connect(url)
                            .ignoreContentType(true)
                            .get().body().text();

                    JSONObject json = new JSONObject(response);
                    Double close = json.getJSONObject("chart")
                            .getJSONArray("result")
                            .getJSONObject(0)
                            .getJSONObject("meta")
                            .getDouble("regularMarketPrice");

                    marketDataService.saveMarketData(
                            "US",
                            symbol,
                            symbol,
                            close * usdKrw
                    );
                } catch (Exception ignored) {}
            }

            log.info("✓ US Top30 Sync Complete");

        } catch (Exception e) {
            log.error("✗ US Sync FAIL: {}", e.getMessage());
        }
    }
}
