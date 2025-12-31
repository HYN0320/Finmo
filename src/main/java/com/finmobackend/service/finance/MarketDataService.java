package com.finmobackend.service.finance;

import com.finmobackend.domain.market.MarketData;
import com.finmobackend.repository.MarketDataRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MarketDataService {

    private final MarketDataRepository marketRepo;


    @Transactional
    public void saveMarketData(String region, String symbol, String name, Double price) {
        if (price == null) return;

        MarketData data = marketRepo.findBySymbol(symbol);

        if (data == null) {
            data = MarketData.builder()
                    .symbol(symbol)
                    .name(name)
                    .region(region)
                    .build();
        }

        data.setPrice(price);
        data.setUpdatedAt(LocalDateTime.now());

        marketRepo.save(data);
    }
    @Transactional
    public void clearRegion(String region) {
        marketRepo.deleteByRegion(region);
    }
    @Transactional
    public void saveTopList(String region, List<MarketData> list) {
        marketRepo.deleteByRegion(region);
        marketRepo.flush(); // 삭제 즉시 반영
        marketRepo.saveAll(list);
    }

}
