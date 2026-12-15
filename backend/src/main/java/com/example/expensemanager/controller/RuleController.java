package com.example.expensemanager.controller;

import com.example.expensemanager.dto.VendorRuleRequest;
import com.example.expensemanager.model.VendorRule;
import com.example.expensemanager.service.RuleService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/rules")
@CrossOrigin(origins = "http://localhost:5174")
public class RuleController {
    private final RuleService service;
    public RuleController(RuleService service) { this.service = service; }

    @GetMapping public List<VendorRule> list() { return service.list(); }
    @PostMapping public VendorRule save(@Valid @RequestBody VendorRuleRequest request) {
        return service.save(request);
    }
}
