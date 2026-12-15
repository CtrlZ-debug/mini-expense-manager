package com.example.expensemanager.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "expenses")
public class Expense {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false) private LocalDate date;
    @Column(nullable = false, precision = 12, scale = 2) private BigDecimal amount;
    @Column(nullable = false) private String vendorName;
    @Column(length = 1000) private String description;
    @Column(nullable = false) private String category;

    protected Expense() {}
    public Expense(LocalDate date, BigDecimal amount, String vendorName, String description, String category) {
        this.date = date; this.amount = amount; this.vendorName = vendorName;
        this.description = description; this.category = category;
    }
    public Long getId() { return id; }
    public LocalDate getDate() { return date; }
    public BigDecimal getAmount() { return amount; }
    public String getVendorName() { return vendorName; }
    public String getDescription() { return description; }
    public String getCategory() { return category; }
}
