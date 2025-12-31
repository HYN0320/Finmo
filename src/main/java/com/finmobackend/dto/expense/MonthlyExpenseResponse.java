package com.finmobackend.dto.expense;

import lombok.Builder;

@Builder
public record MonthlyExpenseResponse(
        String month,
        Integer amount
) {}
