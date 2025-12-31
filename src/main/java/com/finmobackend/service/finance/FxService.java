package com.finmobackend.service.finance;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class FxService {

    private final RestTemplate rest = new RestTemplate();
    private Double usdKrw = 1300.0;

    public Double getUsdKrwRate() {
        try {
            String url = "https://api.exchangerate.host/latest?base=USD&symbols=KRW";
            var res = rest.getForObject(url, java.util.Map.class);
            var rates = (java.util.Map<String, Double>) res.get("rates");
            usdKrw = rates.get("KRW");
        } catch (Exception ignored) {
        }
        return usdKrw;
    }
}
