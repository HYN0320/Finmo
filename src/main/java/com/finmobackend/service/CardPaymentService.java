package com.finmobackend.service;

import com.finmobackend.domain.payment.CardPayment;
import com.finmobackend.repository.CardPaymentRepository;
import com.finmobackend.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CardPaymentService {

    private final CardPaymentRepository cardRepo;
    private final SecurityUtil securityUtil;

    public List<CardPayment> getUpcomingPayments() {
        Long userId = securityUtil.getLoginUserId();
        LocalDate start = LocalDate.now().withDayOfMonth(1);
        LocalDate end = start.plusMonths(1).minusDays(1);

        return cardRepo.findByUser_UserIdAndPayAtBetween(userId, start, end);
    }

    public Long getUpcomingPaymentTotal() {
        return getUpcomingPayments().stream()
                .mapToLong(CardPayment::getAmount)
                .sum();
    }

    public CardPayment add(CardPayment cp) {
        cp.setUser(securityUtil.getLoginUser());
        return cardRepo.save(cp);
    }

    public void delete(Long id) {
        cardRepo.deleteById(id);
    }
}
