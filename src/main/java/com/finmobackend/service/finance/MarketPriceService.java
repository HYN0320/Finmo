package com.finmobackend.service.finance;

import com.finmobackend.domain.asset.Asset;
import com.finmobackend.repository.AssetRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class MarketPriceService {

    private final AssetRepository assetRepository;
    private final AlphaVantageClient usClient;
    private final NaverFinanceCrawler krClient;
    private final CryptoPriceClient cryptoClient;
    private final FxService fxService;
    private final MarketDataService marketDataService;
    private final MarketRankingService rankingService;
    private final DomesticTopService domesticTopService;

    /* 내 자산 기준 실시간 업데이트 */
    @Scheduled(fixedDelay = 900000)
    public void updatePrices() {

        List<Asset> assets = assetRepository.findAllDistinctSymbols();
        Double usdKrw = fxService.getUsdKrwRate();

        for (Asset asset : assets) {

            String symbol = asset.getSymbol();
            String type = asset.getType();
            Double price = null;

            try {
                if (symbol.endsWith(".KS")) {
                    price = krClient.fetchKrStockPrice(symbol);
                } else if ("CRYPTO".equalsIgnoreCase(type)) {
                    Double cryptoUsd = cryptoClient.fetchPrice(symbol);
                    if (cryptoUsd != null) price = cryptoUsd * usdKrw;
                } else {
                    Double usPrice = usClient.fetchPrice(symbol);
                    if (usPrice != null) price = usPrice * usdKrw;
                }

                if (price == null) continue;

                asset.setCurrentPrice(price);
                assetRepository.save(asset);

                marketDataService.saveMarketData(
                        symbol.endsWith(".KS") ? "KR" :
                                "CRYPTO".equalsIgnoreCase(type) ? "CRYPTO" : "US",
                        symbol, asset.getName(), price
                );

            } catch (Exception ex) {
                log.error("Price update failed: symbol={}", symbol);
            }
        }

        log.info("Market price sync complete...");
    }

    /* 국내/해외 TOP30 자동 업데이트 */
    @Scheduled(fixedDelay = 900000, initialDelay = 5000)
    public void syncTop30() {
        domesticTopService.syncDomesticTop30();
        rankingService.syncUsTop30();
    }
}
