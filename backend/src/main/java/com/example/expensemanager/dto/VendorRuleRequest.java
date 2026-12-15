package com.example.expensemanager.dto;

import jakarta.validation.constraints.NotBlank;

public record VendorRuleRequest(@NotBlank String vendorPattern, @NotBlank String category) {}
