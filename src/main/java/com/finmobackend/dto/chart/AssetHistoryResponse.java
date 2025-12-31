package com.finmobackend.dto.chart;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AssetHistoryResponse {
    private String date;
    private double total;
}