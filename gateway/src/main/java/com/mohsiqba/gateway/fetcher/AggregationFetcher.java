package com.mohsiqba.gateway.fetcher;

import com.mohsiqba.gateway.client.GraphQLClient;
import com.mohsiqba.gateway.config.SubgraphConfig;
import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsQuery;
import com.netflix.graphql.dgs.InputArgument;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ============================================================================
 * CONCEPT: Gateway Aggregation - Combining Data from Multiple Services
 * ============================================================================
 * 
 * This is where the Gateway really shines!
 * 
 * These queries demonstrate the power of a gateway:
 * - 'dashboard' combines data from ALL three services
 * - 'orderWithDetails' enriches an order with customer and product data
 * 
 * Without a gateway, the client would need to make multiple API calls
 * and join the data itself. The gateway does this server-side.
 * 
 * ============================================================================
 */
@DgsComponent
public class AggregationFetcher {

    private final GraphQLClient graphQLClient;
    private final SubgraphConfig config;

    public AggregationFetcher(GraphQLClient graphQLClient, SubgraphConfig config) {
        this.graphQLClient = graphQLClient;
        this.config = config;
    }

    /**
     * CONCEPT: Dashboard - Aggregating from ALL services
     * 
     * A single query that combines:
     * - Product count from Catalog Service
     * - User count from User Service
     * - Order count and recent orders from Order Service
     * - Top products from Catalog Service
     */
    @DgsQuery
    public Map<String, Object> dashboard() {
        System.out.println("📊 Building dashboard from multiple services...");

        // Fetch products from Catalog Service
        List<Map<String, Object>> products = graphQLClient.executeAndGetList(
            config.getCatalogUrl(),
            "query { products { sku name price stock } }",
            "products"
        );

        // Fetch users from User Service
        List<Map<String, Object>> users = graphQLClient.executeAndGetList(
            config.getUserUrl(),
            "query { users { id name } }",
            "users"
        );

        // Fetch orders from Order Service
        List<Map<String, Object>> orders = graphQLClient.executeAndGetList(
            config.getOrderUrl(),
            "query { orders { id userId totalAmount status items { sku quantity } } }",
            "orders"
        );

        // Build aggregated dashboard response
        Map<String, Object> dashboard = new HashMap<>();
        dashboard.put("totalProducts", products.size());
        dashboard.put("totalUsers", users.size());
        dashboard.put("totalOrders", orders.size());
        
        // Recent orders (last 3)
        dashboard.put("recentOrders", orders.stream().limit(3).toList());
        
        // Top products (first 3 by stock)
        dashboard.put("topProducts", products.stream().limit(3).toList());

        System.out.println("✅ Dashboard built: " + products.size() + " products, " + 
                          users.size() + " users, " + orders.size() + " orders");

        return dashboard;
    }

    /**
     * CONCEPT: Order with Details - Enriching with data from other services
     * 
     * Given an order ID, this query:
     * 1. Fetches the order from Order Service
     * 2. Fetches the customer from User Service
     * 3. Fetches product details for each item from Catalog Service
     * 4. Combines everything into a rich response
     * 
     * This demonstrates the "BFF" (Backend For Frontend) pattern.
     */
    @DgsQuery
    public Map<String, Object> orderWithDetails(@InputArgument String orderId) {
        System.out.println("📦 Fetching order with details: " + orderId);

        // Step 1: Fetch the order from Order Service
        String orderQuery = """
            query($id: ID!) {
                order(id: $id) {
                    id
                    userId
                    totalAmount
                    status
                    items {
                        sku
                        warehouseId
                        quantity
                        unitPrice
                    }
                }
            }
            """;
        
        Map<String, Object> order = graphQLClient.executeAndGetObject(
            config.getOrderUrl(), 
            orderQuery, 
            "order",
            Map.of("id", orderId)
        );

        if (order == null) {
            return null;
        }

        // Step 2: Fetch the customer from User Service
        String userId = (String) order.get("userId");
        String userQuery = """
            query($id: ID!) {
                user(id: $id) {
                    id
                    name
                    email
                    address {
                        street
                        city
                        country
                    }
                }
            }
            """;
        
        Map<String, Object> customer = graphQLClient.executeAndGetObject(
            config.getUserUrl(),
            userQuery,
            "user",
            Map.of("id", userId)
        );

        // Step 3: Fetch product details for each item
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> items = (List<Map<String, Object>>) order.get("items");
        List<Map<String, Object>> itemsWithProducts = new ArrayList<>();

        for (Map<String, Object> item : items) {
            String sku = (String) item.get("sku");
            String warehouseId = (String) item.get("warehouseId");

            String productQuery = """
                query($sku: String!, $warehouseId: String!) {
                    product(sku: $sku, warehouseId: $warehouseId) {
                        sku
                        warehouseId
                        name
                        price
                        stock
                    }
                }
                """;

            Map<String, Object> product = graphQLClient.executeAndGetObject(
                config.getCatalogUrl(),
                productQuery,
                "product",
                Map.of("sku", sku, "warehouseId", warehouseId)
            );

            Map<String, Object> itemWithProduct = new HashMap<>();
            itemWithProduct.put("quantity", item.get("quantity"));
            itemWithProduct.put("unitPrice", item.get("unitPrice"));
            itemWithProduct.put("product", product);
            itemsWithProducts.add(itemWithProduct);
        }

        // Step 4: Build the enriched response
        Map<String, Object> result = new HashMap<>();
        result.put("order", order);
        result.put("customer", customer);
        result.put("itemsWithProducts", itemsWithProducts);

        System.out.println("✅ Order enriched with customer and product details");

        return result;
    }
}

