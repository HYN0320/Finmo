package com.finmobackend.domain.risk;

import com.finmobackend.domain.asset.Asset;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
@Entity @Table(name = "risk_profile")
public class RiskProfile {

    @Id
    @Column(name = "asset_id")
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "asset_id")
    private Asset asset;

    private Double volatility; // 변동성 %
    private Integer riskScore; // 0~100 위험도

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
