package com.finmobackend.dto.analytics;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Builder;

import java.util.List;
import java.util.Map;

@Builder
public record InsightResponse(
        List<String> insights,
        Integer riskScore,
        String riskDescription,
        TradeSummary tradeSummary,
        Map<String, Object> meta
) {

    @Builder
    public record TradeSummary(
            String summary,
            List<String> patterns
    ) {}
    public static InsightResponse fromJson(String json) {
        try {
            // 코드블록 제거
            String clean = json
                    .replace("```json", "")
                    .replace("```", "")
                    .trim();

            // JSON 앞뒤에 붙은 설명 제거
            if (!clean.startsWith("{")) {
                int idx = clean.indexOf("{");
                if (idx != -1) clean = clean.substring(idx);
            }
            if (!clean.endsWith("}")) {
                int idx = clean.lastIndexOf("}");
                if (idx != -1) clean = clean.substring(0, idx + 1);
            }

            ObjectMapper mapper = new ObjectMapper();
            return mapper.readValue(clean, InsightResponse.class);

        } catch (Exception e) {
            throw new RuntimeException(
                    "AI 응답 JSON 파싱 오류: " + e.getMessage() +
                            "\n===== 원본 문자열 =====\n" + json
            );
        }
    }


}
