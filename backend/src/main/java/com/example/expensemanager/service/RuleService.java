package com.example.expensemanager.service;

import com.example.expensemanager.dto.VendorRuleRequest;
import com.example.expensemanager.model.VendorRule;
import com.example.expensemanager.repository.VendorRuleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class RuleService {
    private final VendorRuleRepository repository;
    public RuleService(VendorRuleRepository repository) { this.repository = repository; }

    public List<VendorRule> list() { return repository.findAll(); }

    @Transactional
    public VendorRule save(VendorRuleRequest request) {
        String pattern = request.vendorPattern().trim().toLowerCase();
        VendorRule rule = repository.findAll().stream()
                .filter(r -> r.getVendorPattern().equalsIgnoreCase(pattern)).findFirst()
                .orElseGet(() -> new VendorRule(pattern, request.category()));
        rule.setCategory(request.category());
        return repository.save(rule);
    }
}
