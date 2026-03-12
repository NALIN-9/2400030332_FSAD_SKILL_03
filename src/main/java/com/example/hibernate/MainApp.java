package com.example.hibernate;

import java.util.Arrays;
import java.util.List;

public class MainApp {
    public static void main(String[] args) {
        ProductDAO dao = new ProductDAO();

        // 2. Add 5-8 additional Product records into the database.
        List<Product> initialProducts = Arrays.asList(
            new Product("Laptop", "Electronics", 1200.00, 10),
            new Product("Smartphone", "Electronics", 800.00, 25),
            new Product("Headphones", "Accessories", 150.00, 50),
            new Product("Desk Chair", "Furniture", 200.00, 15),
            new Product("Monitor", "Electronics", 300.00, 20),
            new Product("Keyboard", "Accessories", 100.00, 0),
            new Product("Mouse", "Accessories", 50.00, 100),
            new Product("Table", "Furniture", 150.00, 5)
        );
        
        System.out.println("--- 2. Inserting Records ---");
        dao.saveAll(initialProducts);
        System.out.println("Inserted " + initialProducts.size() + " products successfully.");

        // 3a. Retrieve all products sorted by price: Ascending
        System.out.println("\n--- 3a. Products sorted by Price (Asc) ---");
        dao.getProductsSortedByPrice(true).forEach(System.out::println);

        // 3b. Retrieve all products sorted by price: Descending
        System.out.println("\n--- 3b. Products sorted by Price (Desc) ---");
        dao.getProductsSortedByPrice(false).forEach(System.out::println);

        // 4. Sort products by quantity (highest first)
        System.out.println("\n--- 4. Products sorted by Quantity (Desc) ---");
        dao.getProductsSortedByQuantityDesc().forEach(System.out::println);

        // 5a. Pagination: First 3 products
        System.out.println("\n--- 5a. Pagination (First 3 products) ---");
        dao.getProductsPaginated(0, 3).forEach(System.out::println);

        // 5b. Pagination: Next 3 products
        System.out.println("\n--- 5b. Pagination (Next 3 products) ---");
        dao.getProductsPaginated(3, 3).forEach(System.out::println);

        // 6a. Count total products
        System.out.println("\n--- 6. Aggregate Operations ---");
        System.out.println("6a. Total products: " + dao.countTotalProducts());

        // 6b. Count products where quantity > 0
        System.out.println("6b. Products with quantity > 0: " + dao.countProductsWithQuantityGreaterThanZero());

        // 6c & 7. Count products grouped by description (GROUP BY)
        System.out.println("\n--- 6c & 7. Group Products by Description ---");
        List<Object[]> grouped = dao.countProductsGroupedByDescription();
        for (Object[] row : grouped) {
            System.out.println("Description: " + row[0] + ", Count: " + row[1]);
        }

        // 6d. Find minimum and maximum price
        Object[] minMax = dao.getMinMaxPrice();
        System.out.println("\n--- 6d. Min and Max Price ---");
        System.out.println("Min Price: " + minMax[0] + ", Max Price: " + minMax[1]);

        // 8. Filter products within a price range
        System.out.println("\n--- 8. Products in Price Range (100 - 500) ---");
        dao.getProductsInPriceRange(100.0, 500.0).forEach(System.out::println);

        // 9a. Names starting with "M"
        System.out.println("\n--- 9. LIKE Queries ---");
        System.out.println("9a. Names starting with 'M':");
        dao.getProductsNameStartingWith("M").forEach(System.out::println);

        // 9b. Names ending with "e"
        System.out.println("\n9b. Names ending with 'e':");
        dao.getProductsNameEndingWith("e").forEach(System.out::println);

        // 9c. Names containing "o"
        System.out.println("\n9c. Names containing 'o':");
        dao.getProductsNameContaining("o").forEach(System.out::println);

        // 9d. Names with exact character length (5 characters)
        System.out.println("\n9d. Names with exactly 5 characters: (e.g., 'Mouse', 'Table')");
        dao.getProductsNameWithExactLength(5).forEach(System.out::println);

        HibernateUtil.shutdown();
    }
}