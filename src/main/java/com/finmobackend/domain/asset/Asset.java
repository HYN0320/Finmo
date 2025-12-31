package com.finmobackend.domain.asset;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.finmobackend.domain.trade.Trade;
import com.finmobackend.domain.user.User;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
@Entity @Table(name = "asset")
public class Asset {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private String name;
    private String symbol;
    private String type; // STOCK / CRYPTO / CASH
    private String market;

    private Double quantity;
    private Double avgPrice;
    private Double currentPrice;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "asset")
    @JsonIgnore
    private List<Trade> trades;
}
