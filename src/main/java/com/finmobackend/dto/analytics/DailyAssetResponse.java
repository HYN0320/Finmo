package com.finmobackend.dto.analytics;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DailyAssetResponse {
    private String date;
    private double value;
}
