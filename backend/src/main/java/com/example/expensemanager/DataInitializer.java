package com.example.expensemanager;

import com.example.expensemanager.model.VendorRule;
import com.example.expensemanager.repository.VendorRuleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner seedVendorRules(VendorRuleRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                repository.saveAll(List.of(
                    new VendorRule("swiggy", "Food"),
                    new VendorRule("zomato", "Food"),
                    new VendorRule("uber", "Travel"),
                    new VendorRule("ola", "Travel"),
                    new VendorRule("amazon", "Shopping"),
                    new VendorRule("flipkart", "Shopping"),
                    new VendorRule("starbucks", "Food"),
                    new VendorRule("netflix", "Entertainment")
                ));
            }
        };
    }
}
