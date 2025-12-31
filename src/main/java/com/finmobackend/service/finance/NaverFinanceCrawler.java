package com.finmobackend.service.finance;

import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class NaverFinanceCrawler {

    public Double fetchKrStockPrice(String symbol) {
        try {
            String url = "https://finance.naver.com/item/main.naver?code=" + symbol.replace(".KS", "");
            var doc = Jsoup.connect(url).get();
            String priceText = doc.selectFirst(".no_today .blind").text();
            return Double.parseDouble(priceText.replace(",", ""));
        } catch (Exception e) {
            log.error("Naver stock fetch failed {}", symbol);
            return null;
        }
    }
}
