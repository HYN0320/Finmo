package com.finmobackend.domain.trade;

import com.finmobackend.domain.asset.Asset;
import com.finmobackend.domain.user.User;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
@Entity @Table(name = "trade")
public class Trade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    private Asset asset;

    private String type; // BUY or SELL
    private Double price;
    private Double quantity;

    private LocalDateTime tradedAt;
}
