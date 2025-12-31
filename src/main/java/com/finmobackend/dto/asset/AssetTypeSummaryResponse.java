package com.finmobackend.dto.asset;

import lombok.Builder;

@Builder
public record AssetTypeSummaryResponse(
        String type,
        Double value,
        Double ratio
) {}
