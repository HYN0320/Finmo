package com.finmobackend.dto.expense;

import lombok.Builder;

@Builder
public record ExpenseCategorySummaryResponse(
        String category,
        Integer amount,
        Double ratio
) {}
