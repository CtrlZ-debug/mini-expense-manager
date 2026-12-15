package com.example.expensemanager.model;

import jakarta.persistence.*;

@Entity
@Table(name = "vendor_rules", uniqueConstraints = @UniqueConstraint(columnNames = "vendorPattern"))
public class VendorRule {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true) private String vendorPattern;
    @Column(nullable = false) private String category;

    protected VendorRule() {}
    public VendorRule(String vendorPattern, String category) {
        this.vendorPattern = vendorPattern.toLowerCase().trim(); this.category = category.trim();
    }
    public Long getId() { return id; }
    public String getVendorPattern() { return vendorPattern; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category.trim(); }
}
