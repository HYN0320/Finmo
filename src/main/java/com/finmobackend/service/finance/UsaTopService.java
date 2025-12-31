package com.finmobackend.service.finance;

import com.finmobackend.domain.market.MarketData;
import lombok.RequiredArgsConstructor;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UsaTopService {

    private final FxService fxService;
    private final MarketDataService marketDataService;

    @Scheduled(cron = "0 30 * * * *") // 30분에 한 번 실행
    public void syncUsTop30() {

        try {
            String url = "https://finance.yahoo.com/most-active";
            Document doc = Jsoup.connect(url).get();

            var rows = doc.select("table tbody tr");

            List<MarketData> list = new ArrayList<>();
            double usdKrw = fxService.getUsdKrwRate();

            for (int i = 0; i < Math.min(30, rows.size()); i++) {
                var row = rows.get(i);

                String symbol = row.select("td:nth-child(1) a").text();
                String name = row.select("td:nth-child(2)").text();
                String priceText = row.select("td:nth-child(3)").text(); // ex: "147.58"
                Double priceUsd = Double.parseDouble(priceText.replace(",", ""));

                list.add(MarketData.builder()
                        .symbol(symbol)
                        .name(name)
                        .region("US")
                        .price(priceUsd * usdKrw) // KRW 변환
                        .updatedAt(LocalDateTime.now())
                        .build());
            }

            marketDataService.saveTopList("US", list);
            System.out.println("USA TOP30 updated.");

        } catch (Exception e) {
            System.err.println("UsaTopService error: " + e.getMessage());
        }
    }
}
