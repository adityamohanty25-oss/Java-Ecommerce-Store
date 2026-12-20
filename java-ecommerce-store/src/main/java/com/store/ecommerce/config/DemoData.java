package com.store.ecommerce.config;

import com.store.ecommerce.model.Product;
import com.store.ecommerce.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.math.BigDecimal;

@Configuration
public class DemoData {
    @Bean
    CommandLineRunner seedProducts(ProductRepository repo) {
        return args -> {
            if (repo.count() == 0) {
                repo.save(new Product("Studio Wireless Headphones", "Rich sound, comfortable fit and all-day battery life.", new BigDecimal("2499.00"), "Audio", "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?auto=format&fit=crop&w=900&q=85", 25));
                repo.save(new Product("Everyday Laptop", "A sleek laptop for study, work and entertainment.", new BigDecimal("54999.00"), "Computers", "https://images.unsplash.com/photo-1496181133206-80ce9b88a853?auto=format&fit=crop&w=900&q=85", 12));
                repo.save(new Product("Minimal Smart Watch", "Track your day with a clean display and smart features.", new BigDecimal("3999.00"), "Wearables", "https://images.unsplash.com/photo-1523275335684-37898b6baf30?auto=format&fit=crop&w=900&q=85", 30));
                repo.save(new Product("Mechanical Keyboard", "A responsive keyboard for work and gaming setups.", new BigDecimal("2799.00"), "Accessories", "https://images.unsplash.com/photo-1587829741301-dc798b83add3?auto=format&fit=crop&w=900&q=85", 18));
                repo.save(new Product("Portable Speaker", "Compact speaker with room-filling sound.", new BigDecimal("1799.00"), "Audio", "https://images.unsplash.com/photo-1608043152269-423dbba4e7e1?auto=format&fit=crop&w=900&q=85", 22));
                repo.save(new Product("Camera Backpack", "Organize your gear with padded compartments.", new BigDecimal("2199.00"), "Accessories", "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?auto=format&fit=crop&w=900&q=85", 15));
            }
        };
    }
}
