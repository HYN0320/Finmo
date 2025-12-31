package com.finmobackend.repository;

import com.finmobackend.domain.payment.CardPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface CardPaymentRepository extends JpaRepository<CardPayment, Long> {
    List<CardPayment> findByUser_UserIdAndPayAtBetween(Long userId, LocalDate start, LocalDate end);
    @Query("SELECT SUM(c.amount) FROM CardPayment c WHERE c.user.userId = :userId AND c.payAt >= CURRENT_DATE")
    Optional<Long> sumExpectedAfterNow(Long userId);
}
