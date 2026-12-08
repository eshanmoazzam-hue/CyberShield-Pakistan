
package com.cybershield.config;

import com.cybershield.domain.Category;
import com.cybershield.repository.CategoryRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class CategorySeeder {

    @Bean
    CommandLineRunner seedCategories(CategoryRepository repository) {
        return args -> {
            List<String> names = List.of(
                    "Online Financial Fraud",
                    "Phishing and Email Scams",
                    "Social Media Impersonation",
                    "Account Hacking",
                    "Cyber Harassment",
                    "Identity Theft",
                    "Malware and Suspicious Links",
                    "Data Privacy Breach",
                    "Other"
            );

            for (String name : names) {
                if (repository.findAll().stream()
                        .noneMatch(category -> category.getName().equals(name))) {

                    Category category = new Category();
                    category.setName(name);
                    category.setDescription("Cyber incident category");
                    repository.save(category);
                }
            }
        };
    }
}
