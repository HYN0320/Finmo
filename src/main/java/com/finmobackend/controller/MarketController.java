package com.finmobackend.controller;

import com.finmobackend.domain.market.MarketData;
import com.finmobackend.repository.MarketDataRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/market")
@RequiredArgsConstructor
public class MarketController {

    private final MarketDataRepository marketRepo;

    @GetMapping("/kr/top")
    public List<MarketData> getKrTop() {
        return marketRepo.findTop30ByRegionOrderByUpdatedAtDesc("KR");
    }

    @GetMapping("/us/top")
    public List<MarketData> getUsTop() {
        return marketRepo.findTop30ByRegionOrderByUpdatedAtDesc("US");
    }

    @GetMapping("/crypto/top")
    public List<MarketData> getCryptoTop() {
        return marketRepo.findTop30ByRegionOrderByUpdatedAtDesc("CRYPTO");
    }
}
