package com.finmobackend.dto.analytics;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AssetPerformance {
    private String name;
    private double profitRate;
}
