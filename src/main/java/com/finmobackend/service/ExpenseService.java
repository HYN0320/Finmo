package com.finmobackend.service;

import com.finmobackend.domain.expense.Expense;
import com.finmobackend.domain.user.User;
import com.finmobackend.dto.expense.ExpenseCategorySummaryResponse;
import com.finmobackend.dto.expense.MonthlyExpenseResponse;
import com.finmobackend.repository.ExpenseRepository;
import com.finmobackend.repository.UserRepository;
import com.finmobackend.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final UserRepository userRepository;
    private final SecurityUtil securityUtil;

    public List<Expense> getThisMonthExpenses() {
        Long userId = securityUtil.getLoginUserId();
        YearMonth month = YearMonth.now();
        LocalDateTime start = month.atDay(1).atStartOfDay();
        LocalDateTime end = start.plusMonths(1);
        return expenseRepository.findByUser_UserIdAndSpentAtBetween(userId, start, end);
    }

    public Expense addExpense(Expense expense) {
        Long userId = securityUtil.getLoginUserId();
        User user = userRepository.findById(userId).orElseThrow();
        expense.setUser(user);
        return expenseRepository.save(expense);
    }
    public List<ExpenseCategorySummaryResponse> getExpenseCategorySummary() {
        Long userId = securityUtil.getLoginUserId();
        var expenses = expenseRepository.findByUser_UserId(userId);

        int total = expenses.stream()
                .mapToInt(e -> e.getAmount())
                .sum();

        return expenses.stream()
                .collect(Collectors.groupingBy(
                        Expense::getCategory,
                        Collectors.summingInt(Expense::getAmount)
                ))
                .entrySet().stream()
                .map(e -> {
                    double ratio = total > 0 ? (e.getValue() / (double) total) * 100 : 0;
                    return ExpenseCategorySummaryResponse.builder()
                            .category(e.getKey())
                            .amount(e.getValue())
                            .ratio(Math.round(ratio * 100) / 100.0)
                            .build();
                })
                .toList();
    }
    public List<MonthlyExpenseResponse> getMonthlyExpenseSummary() {
        Long userId = securityUtil.getLoginUserId();

        // 최근 6개월
        YearMonth now = YearMonth.now();
        YearMonth startMonth = now.minusMonths(5);

        List<MonthlyExpenseResponse> result = new java.util.ArrayList<>();

        for (int i = 0; i < 6; i++) {
            YearMonth month = startMonth.plusMonths(i);
            LocalDateTime start = month.atDay(1).atStartOfDay();
            LocalDateTime end = start.plusMonths(1);

            int total = expenseRepository
                    .findByUser_UserIdAndSpentAtBetween(userId, start, end)
                    .stream()
                    .mapToInt(Expense::getAmount)
                    .sum();

            result.add(MonthlyExpenseResponse.builder()
                    .month(month.toString()) // YYYY-MM 형식
                    .amount(total)
                    .build());
        }

        return result;
    }


}
