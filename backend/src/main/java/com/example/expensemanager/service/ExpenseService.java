package com.example.expensemanager.service;

import com.example.expensemanager.dto.*;
import com.example.expensemanager.model.*;
import com.example.expensemanager.repository.*;
import org.apache.commons.csv.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.math.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;

@Service
public class ExpenseService {
    private final ExpenseRepository expenses;
    private final VendorRuleRepository rules;

    public ExpenseService(ExpenseRepository expenses, VendorRuleRepository rules) {
        this.expenses = expenses; this.rules = rules;
    }

    @Transactional
    public ExpenseResponse add(ExpenseRequest request) {
        validateVendor(request.vendorName());
        Expense saved = expenses.save(new Expense(request.date(), request.amount(),
                request.vendorName().trim(), request.description(), categoryFor(request.vendorName())));
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ExpenseResponse> list() {
        return expenses.findAllByOrderByDateDesc().stream().map(this::toResponse).toList();
    }

    @Transactional
    public Map<String, Object> importCsv(MultipartFile file) throws IOException {
        if (file.isEmpty()) throw new IllegalArgumentException("Please select a non-empty CSV file.");
        int imported = 0;
        List<String> errors = new ArrayList<>();
        try (Reader reader = new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8);
             CSVParser parser = CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true)
                     .setIgnoreHeaderCase(true).setTrim(true).build().parse(reader)) {
            Set<String> headers = parser.getHeaderMap().keySet();
            if (!headers.containsAll(Set.of("date", "amount", "vendorName", "description"))) {
                throw new IllegalArgumentException("CSV headers must be: date,amount,vendorName,description");
            }
            for (CSVRecord row : parser) {
                try {
                    LocalDate date = LocalDate.parse(row.get("date"));
                    BigDecimal amount = new BigDecimal(row.get("amount"));
                    String vendor = row.get("vendorName").trim();
                    if (amount.compareTo(BigDecimal.ZERO) <= 0 || vendor.isBlank())
                        throw new IllegalArgumentException("amount must be positive and vendorName is required");
                    expenses.save(new Expense(date, amount, vendor, row.get("description"), categoryFor(vendor)));
                    imported++;
                } catch (Exception ex) {
                    errors.add("Row " + row.getRecordNumber() + ": " + ex.getMessage());
                }
            }
        }
        return Map.of("imported", imported, "failed", errors.size(), "errors", errors);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> dashboard(String monthText) {
        YearMonth month = (monthText == null || monthText.isBlank())
                ? YearMonth.now() : YearMonth.parse(monthText);
        List<Expense> monthExpenses = expenses.findByDateBetweenOrderByDateDesc(
                month.atDay(1), month.atEndOfMonth());

        Map<String, BigDecimal> categoryTotals = new TreeMap<>();
        Map<String, BigDecimal> vendorTotals = new HashMap<>();
        for (Expense e : monthExpenses) {
            categoryTotals.merge(e.getCategory(), e.getAmount(), BigDecimal::add);
            vendorTotals.merge(e.getVendorName(), e.getAmount(), BigDecimal::add);
        }
        List<Map<String, Object>> topVendors = vendorTotals.entrySet().stream()
                .sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed())
                .limit(5)
                .map(e -> Map.<String, Object>of("vendorName", e.getKey(), "total", e.getValue()))
                .toList();

        List<ExpenseResponse> anomalies = expenses.findAll().stream()
                .filter(this::isAnomaly).map(this::toResponse).toList();
        return Map.of("month", month.toString(), "monthlyTotal",
                monthExpenses.stream().map(Expense::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add),
                "categoryTotals", categoryTotals, "topVendors", topVendors,
                "anomalyCount", anomalies.size(), "anomalies", anomalies);
    }

    private String categoryFor(String vendor) {
        String normalized = vendor.toLowerCase(Locale.ROOT);
        return rules.findAll().stream()
                .filter(r -> normalized.contains(r.getVendorPattern().toLowerCase(Locale.ROOT)))
                .max(Comparator.comparingInt(r -> r.getVendorPattern().length()))
                .map(VendorRule::getCategory).orElse("Other");
    }

    private boolean isAnomaly(Expense target) {
        List<Expense> sameCategoryOthers = expenses.findAll().stream()
                .filter(e -> !Objects.equals(e.getId(), target.getId()))
                .filter(e -> e.getCategory().equalsIgnoreCase(target.getCategory()))
                .toList();
        if (sameCategoryOthers.isEmpty()) return false;
        BigDecimal total = sameCategoryOthers.stream().map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal average = total.divide(BigDecimal.valueOf(sameCategoryOthers.size()), 4, RoundingMode.HALF_UP);
        return target.getAmount().compareTo(average.multiply(BigDecimal.valueOf(3))) > 0;
    }

    private ExpenseResponse toResponse(Expense e) {
        return new ExpenseResponse(e.getId(), e.getDate(), e.getAmount(), e.getVendorName(),
                e.getDescription(), e.getCategory(), isAnomaly(e));
    }
    private void validateVendor(String vendor) {
        if (vendor == null || vendor.isBlank()) throw new IllegalArgumentException("Vendor name is required.");
    }
}
