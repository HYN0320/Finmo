package com.finmobackend.controller;

import com.finmobackend.domain.expense.Expense;
import com.finmobackend.dto.expense.ExpenseCategorySummaryResponse;
import com.finmobackend.dto.expense.MonthlyExpenseResponse;
import com.finmobackend.service.ExpenseService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController @RequiredArgsConstructor
@RequestMapping("/api/expenses")
public class ExpenseController {

    private final ExpenseService expenseService;

    @GetMapping
    public ResponseEntity<List<Expense>> getThisMonth() {
        return ResponseEntity.ok(expenseService.getThisMonthExpenses());
    }

    @PostMapping
    public ResponseEntity<Expense> addExpense(@RequestBody Expense expense) {
        return ResponseEntity.ok(expenseService.addExpense(expense));
    }

    @GetMapping("/summary/category")
    public ResponseEntity<List<ExpenseCategorySummaryResponse>> getExpenseCategorySummary() {
        return ResponseEntity.ok(expenseService.getExpenseCategorySummary());
    }
    @GetMapping("/summary/monthly")
    public ResponseEntity<List<MonthlyExpenseResponse>> getMonthlyExpenseSummary() {
        return ResponseEntity.ok(expenseService.getMonthlyExpenseSummary());
    }


}
