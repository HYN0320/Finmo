package com.finmobackend.dto.analytics;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class AssetRankingResponse {

    private List<AssetPerformance> top5;
    private List<AssetPerformance> worst5;
}
