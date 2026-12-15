package com.example.expensemanager.repository;

import com.example.expensemanager.model.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    List<Expense> findByDateBetweenOrderByDateDesc(LocalDate start, LocalDate end);
    List<Expense> findAllByOrderByDateDesc();
}
