package com.store.ecommerce.service;

import com.store.ecommerce.model.*;
import com.store.ecommerce.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.*;

@Service
public class StoreService {
    private final ProductRepository products;
    private final CustomerOrderRepository orders;

    public StoreService(ProductRepository products, CustomerOrderRepository orders) {
        this.products = products; this.orders = orders;
    }

    public List<Product> searchProducts(String query, String category) {
        List<Product> result;
        if (query != null && !query.isBlank()) {
            result = products.findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(query.trim(), query.trim());
        } else if (category != null && !category.isBlank() && !category.equalsIgnoreCase("All")) {
            result = products.findByCategoryIgnoreCase(category);
        } else {
            result = products.findAll();
        }
        if (category != null && !category.isBlank() && !category.equalsIgnoreCase("All") && query != null && !query.isBlank()) {
            result = result.stream().filter(p -> p.getCategory().equalsIgnoreCase(category)).toList();
        }
        return result;
    }

    public List<String> categories() {
        return products.findAll().stream().map(Product::getCategory).filter(Objects::nonNull).distinct().sorted().toList();
    }
    public Optional<Product> findProduct(Long id) { return products.findById(id); }
    public List<Product> allProducts() { return products.findAll(); }
    public Product saveProduct(Product product) { return products.save(product); }
    public void deleteProduct(Long id) { products.deleteById(id); }

    @Transactional
    public Long placeOrder(String name, String email, String address, Map<Long, Integer> cart) {
        if (cart == null || cart.isEmpty()) throw new IllegalArgumentException("Your cart is empty.");
        CustomerOrder order = new CustomerOrder();
        order.setCustomerName(name.trim());
        order.setEmail(email.trim());
        order.setAddress(address.trim());
        BigDecimal total = BigDecimal.ZERO;
        for (var entry : cart.entrySet()) {
            Product p = products.findById(entry.getKey()).orElseThrow(() -> new IllegalArgumentException("A product is no longer available."));
            int qty = entry.getValue();
            if (qty < 1 || p.getStock() < qty) throw new IllegalArgumentException("Not enough stock for " + p.getName() + ".");
            p.setStock(p.getStock() - qty);
            total = total.add(p.getPrice().multiply(BigDecimal.valueOf(qty)));
            order.addItem(new OrderItem(p.getId(), p.getName(), qty, p.getPrice()));
        }
        order.setTotal(total);
        return orders.save(order).getId();
    }
}
