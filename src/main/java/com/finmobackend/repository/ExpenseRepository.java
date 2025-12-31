package com.finmobackend.repository;

import com.finmobackend.domain.expense.Expense;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    List<Expense> findByUser_UserId(Long userId);
    void deleteByUser_UserId(Long userId);
    List<Expense> findByUser_UserIdAndSpentAtBetween(
            Long userId,
            LocalDateTime start,
            LocalDateTime end
    );
}
