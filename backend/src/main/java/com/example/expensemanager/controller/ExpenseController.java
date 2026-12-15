package com.example.expensemanager.controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import com.example.expensemanager.dto.*;
import com.example.expensemanager.service.ExpenseService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.*;
@CrossOrigin(origins = "http://localhost:5174")
@RestController
@RequestMapping("/api")

public class ExpenseController {
    private final ExpenseService service;
    public ExpenseController(ExpenseService service) { this.service = service; }

    @PostMapping("/expenses")
    public ExpenseResponse add(@Valid @RequestBody ExpenseRequest request) { return service.add(request); }

    @GetMapping("/expenses")
    public List<ExpenseResponse> list() { return service.list(); }

    @PostMapping(value = "/expenses/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, Object> importCsv(@RequestParam("file") MultipartFile file) throws IOException {
        return service.importCsv(file);
    }

    @GetMapping("/dashboard")
    public Map<String, Object> dashboard(@RequestParam(required = false) String month) {
        return service.dashboard(month);
    }
}
