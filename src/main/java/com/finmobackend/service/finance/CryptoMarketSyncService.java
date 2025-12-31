package com.finmobackend.service.finance;

import com.finmobackend.domain.market.MarketData;
import com.finmobackend.repository.MarketDataRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class CryptoMarketSyncService {

    private final RestTemplate rest = new RestTemplate();
    private final MarketDataRepository marketRepo;

    @Scheduled(fixedDelay = 900000) // 15분마다
    public void fetchTop30Crypto() {

        try {
            String url = "https://api.coingecko.com/api/v3/coins/markets" +
                    "?vs_currency=usd&order=market_cap_desc&per_page=30&page=1";

            List<Map<String, Object>> coins = rest.getForObject(url, List.class);
            if (coins == null) return;

            for (Map<String, Object> coin : coins) {
                String id = (String) coin.get("id");
                String symbol = ((String) coin.get("symbol")).toUpperCase();
                String name = (String) coin.get("name");
                Double price = ((Number) coin.get("current_price")).doubleValue();

                MarketData data = marketRepo.findBySymbol(symbol);
                if (data == null) {
                    data = MarketData.builder()
                            .symbol(symbol)
                            .name(name)
                            .region("CRYPTO")
                            .build();
                }

                data.setPrice(price);
                data.setUpdatedAt(LocalDateTime.now());
                marketRepo.save(data);
            }

            log.info("Crypto TOP30 sync complete");

        } catch (Exception e) {
            log.error("Crypto TOP30 sync failed", e);
        }
    }
}
