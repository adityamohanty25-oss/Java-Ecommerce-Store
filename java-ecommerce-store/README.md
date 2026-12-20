# ShopSphere 🛍️
### Java Full-Stack E-Commerce Application

ShopSphere is a modern e-commerce web application built with Java and Spring Boot, featuring product search, shopping cart, checkout, and inventory management.

##  Features
- 🛒 Product browsing and search
- 🔎 Category-based filtering
- 🛍️ Shopping cart management
- 📦 Checkout and order processing
- ⚙️ Product CRUD operations
- 🗄️ MySQL database integration
- 📱 Responsive user interface

## 🛠️ Tech Stack
**Backend:** Java, Spring Boot, Spring Data JPA  
**Frontend:** Thymeleaf, HTML, CSS, JavaScript  
**Database:** MySQL  
**Build Tool:** Maven

## 🚀 Getting Started

1. Create a MySQL database named `ecommerce_store`.
2. Configure your database credentials using environment variables.
3. Run the application:

```bash
mvn spring-boot:run
```

4. Visit **http://localhost:8080**

## ⚠️ Note
This project is built for learning purposes. Authentication and payment integration are not included.


## Main project structure

```text
java-ecommerce-store/
├── src/main/java/com/store/ecommerce/
│   ├── config/DemoData.java
│   ├── controller/StoreController.java
│   ├── model/CustomerOrder.java
│   ├── model/OrderItem.java
│   ├── model/Product.java
│   ├── repository/CustomerOrderRepository.java
│   ├── repository/ProductRepository.java
│   └── service/StoreService.java
├── src/main/resources/
│   ├── static/css/style.css
│   ├── static/js/app.js
│   ├── templates/
│   └── application.properties
├── .gitignore
└── pom.xml
```
