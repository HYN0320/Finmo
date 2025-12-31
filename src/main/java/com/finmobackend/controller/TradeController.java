package com.finmobackend.controller;

import com.finmobackend.domain.trade.Trade;
import com.finmobackend.service.TradeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController @RequiredArgsConstructor
@RequestMapping("/api/trades")
public class TradeController {

    private final TradeService tradeService;

    @PostMapping("/{assetId}")
    public ResponseEntity<Trade> addTrade(@PathVariable Long assetId, @RequestBody Trade trade) {
        return ResponseEntity.ok(tradeService.addTrade(assetId, trade));
    }

    @GetMapping("/{assetId}")
    public ResponseEntity<List<Trade>> getTrades(@PathVariable Long assetId) {
        return ResponseEntity.ok(tradeService.getTrades(assetId));
    }
    @GetMapping("/summary")
    public ResponseEntity<?> getProfitSummary() {
        return ResponseEntity.ok(tradeService.getProfitSummary());
    }

}
