package com.finmobackend.service.finance;

import lombok.RequiredArgsConstructor;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@RequiredArgsConstructor
public class AlphaVantageClient {

    @Value("${alphavantage.api-key}")
    private String apiKey;

    private final RestTemplate restTemplate = new RestTemplate();

    public Double fetchPrice(String symbol) {
        try {
            String url =
                    "https://www.alphavantage.co/query?function=GLOBAL_QUOTE&symbol=" +
                            symbol +
                            "&apikey=" + apiKey;

            String response = restTemplate.getForObject(url, String.class);

            JSONObject json = new JSONObject(response);
            JSONObject quote = json.getJSONObject("Global Quote");

            return quote.getDouble("05. price");

        } catch (Exception e) {
            System.out.println("AlphaVantage Error: " + symbol);
            return null;
        }
    }
}
