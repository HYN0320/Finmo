package com.finmobackend.domain.payment;

import com.finmobackend.domain.user.User;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
@Setter
public class CardPayment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private User user;

    private String cardName;
    private Long amount;
    private LocalDate payAt;

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}
