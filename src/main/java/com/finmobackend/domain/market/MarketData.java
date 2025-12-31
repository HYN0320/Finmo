package com.finmobackend.domain.market;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class MarketData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String symbol;      // e.g. 005930.KS, AAPL, BTC
    private String name;        // 삼성전자, Apple, 비트코인
    private String region;      // KR, US, CRYPTO
    private Double price;       // 현재가
    private LocalDateTime updatedAt;
}
