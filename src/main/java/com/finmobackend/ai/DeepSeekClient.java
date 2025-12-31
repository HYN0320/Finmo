package com.finmobackend.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
public class DeepSeekClient {

    @Value("${deepseek.api-key}")
    private String apiKey;

    private static final String MODEL = "deepseek-chat";
    private static final MediaType JSON = MediaType.parse("application/json");

    private final ObjectMapper mapper = new ObjectMapper();

    // OkHttpClient 재사용 + 타임아웃 증가
    private final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build();

    public String chat(String prompt) {
        try {
            String safePrompt = escape(prompt);

            String bodyJson = """
            {
              "model": "%s",
              "messages": [
                { "role": "user", "content": "%s" }
              ]
            }
            """.formatted(MODEL, safePrompt);

            RequestBody body = RequestBody.create(bodyJson, JSON);

            Request request = new Request.Builder()
                    .url("https://api.deepseek.com/chat/completions")
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .post(body)
                    .build();

            Response response = client.newCall(request).execute();

            if (!response.isSuccessful()) {
                throw new RuntimeException("DeepSeek API 오류: " + response.code());
            }

            ResponseBody responseBody = response.body();
            if (responseBody == null) {
                throw new RuntimeException("DeepSeek 응답이 비어 있음");
            }

            return extract(responseBody.string());

        } catch (Exception e) {
            throw new RuntimeException("DeepSeek 호출 실패: " + e.getMessage());
        }
    }

    private String extract(String raw) {
        try {
            JsonNode root = mapper.readTree(raw);
            return root
                    .path("choices")
                    .get(0)
                    .path("message")
                    .path("content")
                    .asText();
        } catch (Exception e) {
            return raw;
        }
    }

    // JSON 안전 문자열로 변환
    private String escape(String s) {
        return s
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", " ");
    }
}
