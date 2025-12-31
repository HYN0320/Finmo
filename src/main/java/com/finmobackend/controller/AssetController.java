package com.finmobackend.controller;

import com.finmobackend.domain.asset.Asset;
import com.finmobackend.dto.analytics.DailyAssetResponse;
import com.finmobackend.dto.asset.AssetTypeSummaryResponse;
import com.finmobackend.service.AssetService;
import com.finmobackend.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController @RequiredArgsConstructor
@RequestMapping("/api/assets")
public class AssetController {

    private final AssetService assetService;
    private final SecurityUtil securityUtil;

    @GetMapping
    public ResponseEntity<List<Asset>> getAssets() {
        return ResponseEntity.ok(assetService.getAssets());
    }

    @PostMapping
    public ResponseEntity<Asset> addAsset(@RequestBody Asset asset) {
        return ResponseEntity.ok(assetService.addAsset(asset));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAsset(@PathVariable Long id) {
        assetService.deleteAsset(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/summary/type")
    public ResponseEntity<List<AssetTypeSummaryResponse>> getAssetTypeSummary() {
        return ResponseEntity.ok(assetService.getAssetTypeSummary());
    }
    @GetMapping("/month-value")
    public ResponseEntity<List<DailyAssetResponse>> getMonthlyHistory() {
        Long userId = securityUtil.getLoginUserId();
        return ResponseEntity.ok(assetService.getMonthlyAssetHistory(userId));
    }

}
