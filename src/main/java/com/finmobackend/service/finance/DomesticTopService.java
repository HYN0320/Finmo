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
public class DomesticTopService {

    private final MarketDataService marketDataService;

    // 1시간마다 국내 Top30 업데이트
    @Scheduled(fixedDelay = 1800000, initialDelay = 5000)
    public void syncDomesticTop30() {

        try {
            String url = "https://finance.naver.com/sise/sise_quant.naver";
            Document doc = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64)")
                    .timeout(5000)
                    .get();

            // tbody › tr 만 선택해야 정상 종목 row만 가져옴
            var rows = doc.select("table.type_2 tbody tr");

            List<MarketData> list = new ArrayList<>();
            int count = 0;

            LocalDateTime now = LocalDateTime.now();
            int index = 0; // updatedAt을 서로 다르게 하기 위한 index

            for (var row : rows) {
                if (count >= 30) break;

                var tds = row.select("td");
                if (tds.size() < 3) continue;  // 가격 td 포함 최소 3개 필요

                var nameEl = row.selectFirst("td a");
                if (nameEl == null) continue;

                String name = nameEl.text();
                String href = nameEl.attr("href");

                if (!href.contains("code=")) continue;

                String code = href.substring(href.lastIndexOf("=") + 1) + ".KS";

                // 가격 td는 index 2
                String priceText = tds.get(2).text().replace(",", "").trim();
                if (!priceText.matches("\\d+")) continue;

                Double price = Double.valueOf(priceText);

                // updatedAt을 서로 다르게 넣어서 정렬 문제 해결
                LocalDateTime updated = now.plusNanos(index);

                list.add(
                        MarketData.builder()
                                .symbol(code)
                                .name(name)
                                .region("KR")
                                .price(price)
                                .updatedAt(updated)
                                .build()
                );

                index++;
                count++;
            }

            marketDataService.saveTopList("KR", list);
            System.out.println("Domestic TOP30 updated. count=" + count);

        } catch (Exception e) {
            System.err.println("DomesticTopService error: " + e.getMessage());
        }
    }
}
