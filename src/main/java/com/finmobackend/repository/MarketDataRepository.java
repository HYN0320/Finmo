package com.finmobackend.repository;

import com.finmobackend.domain.market.MarketData;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MarketDataRepository extends JpaRepository<MarketData, Long> {

    List<MarketData> findTop30ByRegionOrderByUpdatedAtDesc(String region);

    void deleteByRegion(String region);

    boolean existsBySymbol(String symbol);

    MarketData findBySymbol(String symbol);
}
