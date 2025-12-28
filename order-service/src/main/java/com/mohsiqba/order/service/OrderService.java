package com.mohsiqba.order.service;

import com.mohsiqba.order.domain.Order;
import com.mohsiqba.order.domain.OrderItem;
import com.mohsiqba.order.domain.OrderStatus;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class OrderService {

    private static final Map<String, Order> ORDERS = new LinkedHashMap<>();
    private static final Map<String, Integer> PRODUCT_PURCHASE_COUNT = new HashMap<>();
    private static final Map<String, String> PRODUCT_LAST_ORDERED = new HashMap<>();
    private static final Map<String, Double> USER_TOTAL_SPENT = new HashMap<>();

    static {
        // Order 1 - User 1 (Alice)
        ORDERS.put("ORD-001", new Order(
            "ORD-001", "U1",
            List.of(
                new OrderItem("ITEM-1", "P1", "SKU001", "WH1", 2, 999.00),
                new OrderItem("ITEM-2", "P3", "SKU003", "WH1", 1, 249.00)
            ),
            2247.00, OrderStatus.SHIPPED, "2024-01-15T10:30:00Z"
        ));

        // Order 2 - User 2 (Bob)
        ORDERS.put("ORD-002", new Order(
            "ORD-002", "U2",
            List.of(
                new OrderItem("ITEM-3", "P2", "SKU002", "WH1", 1, 1999.00)
            ),
            1999.00, OrderStatus.DELIVERED, "2024-01-10T14:00:00Z"
        ));

        // Order 3 - User 1 (Alice's second order)
        ORDERS.put("ORD-003", new Order(
            "ORD-003", "U1",
            List.of(
                new OrderItem("ITEM-4", "P5", "SKU004", "WH1", 1, 799.00),
                new OrderItem("ITEM-5", "P1", "SKU001", "WH2", 1, 999.00)
            ),
            1798.00, OrderStatus.PENDING, "2024-01-20T09:00:00Z"
        ));

        // Initialize purchase counts
        PRODUCT_PURCHASE_COUNT.put("P1", 3);  // iPhone ordered 3 times
        PRODUCT_PURCHASE_COUNT.put("P2", 1);
        PRODUCT_PURCHASE_COUNT.put("P3", 1);
        PRODUCT_PURCHASE_COUNT.put("P5", 1);

        // Initialize last ordered dates
        PRODUCT_LAST_ORDERED.put("P1", "2024-01-20T09:00:00Z");
        PRODUCT_LAST_ORDERED.put("P2", "2024-01-10T14:00:00Z");
        PRODUCT_LAST_ORDERED.put("P3", "2024-01-15T10:30:00Z");
        PRODUCT_LAST_ORDERED.put("P5", "2024-01-20T09:00:00Z");

        // Initialize user spending
        USER_TOTAL_SPENT.put("U1", 4045.00);
        USER_TOTAL_SPENT.put("U2", 1999.00);
    }

    public List<Order> findAll() {
        return new ArrayList<>(ORDERS.values());
    }

    public Order findById(String id) {
        return ORDERS.get(id);
    }

    public List<Order> findByUserId(String userId) {
        return ORDERS.values().stream()
            .filter(o -> o.userId().equals(userId))
            .toList();
    }

    public int getProductPurchaseCount(String productId) {
        return PRODUCT_PURCHASE_COUNT.getOrDefault(productId, 0);
    }

    public String getProductLastOrderedAt(String productId) {
        return PRODUCT_LAST_ORDERED.get(productId);
    }

    public int getUserTotalOrders(String userId) {
        return (int) ORDERS.values().stream()
            .filter(o -> o.userId().equals(userId))
            .count();
    }

    public double getUserTotalSpent(String userId) {
        return USER_TOTAL_SPENT.getOrDefault(userId, 0.0);
    }

    /**
     * Calculate shipping estimate based on weight
     * This demonstrates @requires - we need 'weight' from catalog-service
     */
    public String calculateShippingEstimate(double weight) {
        if (weight < 0.1) {
            return "1-2 business days (lightweight envelope)";
        } else if (weight < 0.5) {
            return "2-3 business days (small package)";
        } else if (weight < 2.0) {
            return "3-5 business days (standard shipping)";
        } else if (weight < 10.0) {
            return "5-7 business days (heavy package)";
        } else {
            return "7-14 business days (freight shipping)";
        }
    }

    // ========== @shareable: Price (order-service version) ==========
    
    private static final Map<String, Double> PRODUCT_PRICES = Map.of(
        "P1", 999.00,
        "P2", 1999.00,
        "P3", 249.00,
        "P4", 999.00,
        "P5", 799.00
    );

    /**
     * Get product price from order-service perspective
     * Could include discounts, promotions, etc.
     */
    public Double getProductPrice(String productId) {
        return PRODUCT_PRICES.get(productId);
    }

    // ========== @override: Stock (order-service takes over) ==========
    
    private static final Map<String, Integer> REAL_TIME_STOCK = new HashMap<>();
    
    static {
        // Real-time stock after accounting for orders
        // Lower than catalog's stock because orders reduced it
        REAL_TIME_STOCK.put("P1", 47);  // Was 50, 3 sold
        REAL_TIME_STOCK.put("P2", 24);  // Was 25, 1 sold
        REAL_TIME_STOCK.put("P3", 99);  // Was 100, 1 sold
        REAL_TIME_STOCK.put("P4", 29);  // Was 30, 1 sold
        REAL_TIME_STOCK.put("P5", 39);  // Was 40, 1 sold
    }

    /**
     * Get real-time stock from order-service
     * This overrides catalog-service's stock field
     */
    public int getRealTimeStock(String productId) {
        return REAL_TIME_STOCK.getOrDefault(productId, 0);
    }
}
