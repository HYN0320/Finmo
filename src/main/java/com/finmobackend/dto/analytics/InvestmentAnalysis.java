package com.finmobackend.dto.analytics;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class InvestmentAnalysis {

    private String name;
    private double investedAmount;
    private double currentValue;
}
