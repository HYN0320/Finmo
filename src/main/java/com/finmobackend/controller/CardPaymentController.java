package com.finmobackend.controller;

import com.finmobackend.domain.payment.CardPayment;
import com.finmobackend.service.CardPaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/card-payments")
public class CardPaymentController {

    private final CardPaymentService cardService;

    @GetMapping
    public ResponseEntity<List<CardPayment>> list() {
        return ResponseEntity.ok(cardService.getUpcomingPayments());
    }

    @PostMapping
    public ResponseEntity<CardPayment> create(@RequestBody CardPayment cp) {
        return ResponseEntity.ok(cardService.add(cp));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        cardService.delete(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/total")
    public ResponseEntity<Long> getTotal() {
        return ResponseEntity.ok(cardService.getUpcomingPaymentTotal());
    }
}
