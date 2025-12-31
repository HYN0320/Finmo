package com.finmobackend.service.finance;

import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
public class CryptoPriceClient {

    private final RestTemplate rest = new RestTemplate();
    private final Map<String, Double> cache = new HashMap<>();

    // 심볼 매핑 테이블
    private static final Map<String, String> symbolMap = Map.of(
            "BTC", "bitcoin",
            "ETH", "ethereum",
            "XRP", "ripple"
    ); // 필요 시 확장

    public Double fetchPrice(String symbol) {
        try {
            if (!symbolMap.containsKey(symbol)) return null;

            // 매핑된 ID 사용
            String ids = String.join(",", symbolMap.values());
            String url = "https://api.coingecko.com/api/v3/simple/price?ids=" +
                    ids + "&vs_currencies=usd";

            String res = rest.getForObject(url, String.class);
            JSONObject json = new JSONObject(res);

            // 캐시에 저장
            symbolMap.forEach((sym, id) -> {
                if (json.has(id)) {
                    cache.put(sym, json.getJSONObject(id).getDouble("usd"));
                }
            });

        } catch (Exception e) {
            log.error("Crypto API ERROR: {}", symbol);
        }

        // 캐시 데이터라도 반환
        return cache.get(symbol);
    }
}
