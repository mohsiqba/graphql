package com.mohsiqba.catalog.service;

import com.mohsiqba.catalog.domain.*;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ProductService {

    // Sample products with @inaccessible internal fields
    private static final Map<String, Product> PRODUCTS_BY_ID = new HashMap<>();
    private static final Map<String, Product> PRODUCTS_BY_SKU = new HashMap<>();
    
    private static final Map<String, Category> CATEGORIES = Map.of(
        "CAT1", new Category("CAT1", "Electronics", "Electronic devices"),
        "CAT2", new Category("CAT2", "Accessories", "Device accessories"),
        "CAT3", new Category("CAT3", "Wearables", "Wearable technology")
    );

    private static final Map<String, Warehouse> WAREHOUSES_BY_ID = new HashMap<>();
    private static final Map<String, Warehouse> WAREHOUSES_BY_CODE = new HashMap<>();

    static {
        // Initialize products with internal fields (@inaccessible)
        List<Product> products = List.of(
            new Product("P1", "SKU001", "WH1", "iPhone 15 Pro", "Latest iPhone", 
                999.00, 0.2, 50, "CAT1",
                750.00, "SUPP-APPLE-001"),  // internalCostPrice, internalSupplierId
            new Product("P2", "SKU002", "WH1", "MacBook Pro 14", "M3 Pro chip", 
                1999.00, 1.6, 25, "CAT1",
                1500.00, "SUPP-APPLE-001"),
            new Product("P3", "SKU003", "WH1", "AirPods Pro", "Active noise cancellation", 
                249.00, 0.05, 100, "CAT2",
                150.00, "SUPP-APPLE-001"),
            new Product("P4", "SKU001", "WH2", "iPhone 15 Pro", "Latest iPhone", 
                999.00, 0.2, 30, "CAT1",
                750.00, "SUPP-APPLE-002"),
            new Product("P5", "SKU004", "WH1", "Apple Watch Ultra", "Rugged smartwatch", 
                799.00, 0.06, 40, "CAT3",
                550.00, "SUPP-APPLE-001")
        );
        
        for (Product p : products) {
            PRODUCTS_BY_ID.put(p.id(), p);
            PRODUCTS_BY_SKU.put(p.sku() + "-" + p.warehouseId(), p);
        }

        // Initialize warehouses
        List<Warehouse> warehouses = List.of(
            new Warehouse("1", "WH1", "East Coast Hub", "New York, USA", 10000),
            new Warehouse("2", "WH2", "West Coast Hub", "Los Angeles, USA", 8000)
        );
        
        for (Warehouse w : warehouses) {
            WAREHOUSES_BY_ID.put(w.id(), w);
            WAREHOUSES_BY_CODE.put(w.code(), w);
        }
    }

    // ========== Product Operations ==========

    public List<Product> findAllProducts() {
        return new ArrayList<>(PRODUCTS_BY_ID.values());
    }

    public Product findProductById(String id) {
        System.out.println("📦 Finding product by id: " + id);
        return PRODUCTS_BY_ID.get(id);
    }

    public Product findProductBySku(String sku, String warehouseId) {
        System.out.println("📦 Finding product by sku: " + sku + ", warehouseId: " + warehouseId);
        return PRODUCTS_BY_SKU.get(sku + "-" + warehouseId);
    }

    public List<Product> findProductsByCategory(String categoryId) {
        return PRODUCTS_BY_ID.values().stream()
            .filter(p -> p.categoryId().equals(categoryId))
            .toList();
    }

    // ========== Category Operations ==========

    public List<Category> findAllCategories() {
        return new ArrayList<>(CATEGORIES.values());
    }

    public Category findCategoryById(String id) {
        System.out.println("📁 Finding category by id: " + id);
        return CATEGORIES.get(id);
    }

    public Map<String, Category> findCategoriesByIds(Set<String> ids) {
        System.out.println("📁 Batch loading " + ids.size() + " categories");
        return ids.stream()
            .filter(CATEGORIES::containsKey)
            .collect(Collectors.toMap(id -> id, CATEGORIES::get));
    }

    // ========== Warehouse Operations ==========

    public Warehouse findWarehouseById(String id) {
        System.out.println("🏭 Finding warehouse by id: " + id);
        return WAREHOUSES_BY_ID.get(id);
    }

    public Warehouse findWarehouseByCode(String code) {
        System.out.println("🏭 Finding warehouse by code: " + code);
        return WAREHOUSES_BY_CODE.get(code);
    }

    /**
     * Batch load products by composite keys (sku + warehouseId)
     * Used by ProductDataLoader for efficient batching
     */
    public Map<ProductKey, Product> findByKeys(Set<ProductKey> keys) {
        System.out.println("📦 Batch loading " + keys.size() + " products by composite keys");
        return keys.stream()
            .map(key -> findProductBySku(key.sku(), key.warehouseId()))
            .filter(Objects::nonNull)
            .collect(Collectors.toMap(
                p -> new ProductKey(p.sku(), p.warehouseId()),
                Function.identity()
            ));
    }
}
