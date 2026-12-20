package com.store.ecommerce.controller;

import com.store.ecommerce.model.Product;
import com.store.ecommerce.service.StoreService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.*;

@Controller
public class StoreController {
    private final StoreService store;
    public StoreController(StoreService store) { this.store = store; }

    @SuppressWarnings("unchecked")
    private Map<Long, Integer> cart(HttpSession session) {
        Map<Long, Integer> cart = (Map<Long, Integer>) session.getAttribute("cart");
        if (cart == null) { cart = new LinkedHashMap<>(); session.setAttribute("cart", cart); }
        return cart;
    }

    @ModelAttribute
    public void common(Model model, HttpSession session) {
        model.addAttribute("cartCount", cart(session).values().stream().mapToInt(Integer::intValue).sum());
    }

    @GetMapping("/")
    public String home(@RequestParam(required = false) String q,
                       @RequestParam(required = false) String category, Model model) {
        model.addAttribute("products", store.searchProducts(q, category));
        model.addAttribute("categories", store.categories());
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("selectedCategory", category == null ? "All" : category);
        return "index";
    }

    @GetMapping("/product/{id}")
    public String product(@PathVariable Long id, Model model) {
        Product product = store.findProduct(id).orElse(null);
        if (product == null) return "redirect:/";
        model.addAttribute("product", product);
        return "product";
    }

    @PostMapping("/cart/add/{id}")
    public String addToCart(@PathVariable Long id, @RequestParam(defaultValue = "1") int quantity,
                            HttpSession session, RedirectAttributes redirect) {
        Product p = store.findProduct(id).orElse(null);
        if (p == null || p.getStock() < 1) {
            redirect.addFlashAttribute("error", "This product is currently unavailable.");
            return "redirect:/";
        }
        int qty = Math.max(1, Math.min(quantity, p.getStock()));
        Map<Long, Integer> cart = cart(session);
        cart.put(id, Math.min(p.getStock(), cart.getOrDefault(id, 0) + qty));
        redirect.addFlashAttribute("message", "Added to your cart.");
        return "redirect:/cart";
    }

    @GetMapping("/cart")
    public String showCart(HttpSession session, Model model) {
        Map<Long, Integer> cart = cart(session);
        List<Map<String, Object>> lines = new ArrayList<>();
        java.math.BigDecimal total = java.math.BigDecimal.ZERO;
        for (var e : cart.entrySet()) {
            Product p = store.findProduct(e.getKey()).orElse(null);
            if (p != null) {
                java.math.BigDecimal subtotal = p.getPrice().multiply(java.math.BigDecimal.valueOf(e.getValue()));
                Map<String, Object> line = new HashMap<>();
                line.put("product", p); line.put("quantity", e.getValue()); line.put("subtotal", subtotal);
                lines.add(line); total = total.add(subtotal);
            }
        }
        model.addAttribute("lines", lines); model.addAttribute("total", total);
        return "cart";
    }

    @PostMapping("/cart/update/{id}")
    public String updateCart(@PathVariable Long id, @RequestParam int quantity, HttpSession session) {
        Map<Long, Integer> cart = cart(session);
        if (quantity <= 0) cart.remove(id);
        else {
            Product p = store.findProduct(id).orElse(null);
            if (p == null) cart.remove(id); else cart.put(id, Math.min(quantity, p.getStock()));
        }
        return "redirect:/cart";
    }

    @PostMapping("/cart/remove/{id}")
    public String removeFromCart(@PathVariable Long id, HttpSession session) {
        cart(session).remove(id); return "redirect:/cart";
    }

    @GetMapping("/checkout")
    public String checkout(HttpSession session, Model model, RedirectAttributes redirect) {
        if (cart(session).isEmpty()) { redirect.addFlashAttribute("error", "Your cart is empty."); return "redirect:/cart"; }
        model.addAttribute("customer", new CheckoutForm());
        return "checkout";
    }

    @PostMapping("/checkout")
    public String placeOrder(@Valid @ModelAttribute("customer") CheckoutForm form, BindingResult result,
                             HttpSession session, Model model) {
        if (result.hasErrors()) return "checkout";
        try {
            Long orderId = store.placeOrder(form.getName(), form.getEmail(), form.getAddress(), cart(session));
            session.removeAttribute("cart");
            model.addAttribute("orderId", orderId);
            return "success";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            return "checkout";
        }
    }

    @GetMapping("/admin/products")
    public String adminProducts(Model model) {
        model.addAttribute("products", store.allProducts());
        return "admin";
    }
    @GetMapping("/admin/products/new")
    public String newProduct(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("formTitle", "Add product");
        return "product-form";
    }
    @GetMapping("/admin/products/{id}/edit")
    public String editProduct(@PathVariable Long id, Model model) {
        Product p = store.findProduct(id).orElse(null);
        if (p == null) return "redirect:/admin/products";
        model.addAttribute("product", p); model.addAttribute("formTitle", "Edit product");
        return "product-form";
    }
    @PostMapping("/admin/products/save")
    public String saveProduct(@Valid @ModelAttribute Product product, BindingResult result, Model model,
                              RedirectAttributes redirect) {
        if (result.hasErrors()) {
            model.addAttribute("formTitle", product.getId() == null ? "Add product" : "Edit product");
            return "product-form";
        }
        store.saveProduct(product);
        redirect.addFlashAttribute("message", "Product saved successfully.");
        return "redirect:/admin/products";
    }
    @PostMapping("/admin/products/{id}/delete")
    public String deleteProduct(@PathVariable Long id, RedirectAttributes redirect) {
        store.deleteProduct(id);
        redirect.addFlashAttribute("message", "Product deleted.");
        return "redirect:/admin/products";
    }

    public static class CheckoutForm {
        @jakarta.validation.constraints.NotBlank @jakarta.validation.constraints.Size(max=100)
        private String name;
        @jakarta.validation.constraints.NotBlank @jakarta.validation.constraints.Email
        private String email;
        @jakarta.validation.constraints.NotBlank @jakarta.validation.constraints.Size(max=1000)
        private String address;
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getAddress() { return address; }
        public void setAddress(String address) { this.address = address; }
    }
}
