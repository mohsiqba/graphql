# GraphQL Federation Annotations - Complete Guide

This document explains all GraphQL Federation annotations implemented in this repository, with code examples from the actual implementation.

> **Note:** This project uses **DGS 9.1.2** with **Federation 2.3** support.

## Table of Contents

1. [@key - Entity Identity](#key---entity-identity)
2. [@external - External Fields](#external---external-fields)
3. [@extends - Entity Extension](#extends---entity-extension)
4. [@requires - Field Dependencies](#requires---field-dependencies)
5. [@provides - Performance Optimization](#provides---performance-optimization)
6. [@shareable - Shared Fields](#shareable---shared-fields) ✅ Implemented
7. [@override - Field Override](#override---field-override) ✅ Implemented
8. [@inaccessible - Hidden Fields](#inaccessible---hidden-fields) ✅ Implemented
9. [DGS Framework Annotations](#dgs-framework-annotations)

---

## Federation 2.0 Setup

Each schema must include the Federation 2.0 link directive:

```graphql
extend schema @link(
  url: "https://specs.apollo.dev/federation/v2.3"
  import: ["@key", "@external", "@extends", "@requires", "@provides", "@shareable", "@override", "@inaccessible"]
)
```

---

## @key - Entity Identity

The `@key` directive defines how to uniquely identify an entity across services.

### Simple Key

```graphql
# user-service schema
type User @key(fields: "id") {
  id: ID!
  email: String!
  name: String!
}
```

### Composite Key (Multiple Fields)

```graphql
# catalog-service schema
type Product @key(fields: "id") @key(fields: "sku warehouseId") {
  id: ID!
  sku: String!
  warehouseId: String!
  name: String!
}
```

### Java Implementation

```java
@DgsEntityFetcher(name = "Product")
public Product resolveProduct(Map<String, Object> values) {
    if (values.containsKey("id")) {
        return productService.findProductById((String) values.get("id"));
    }
    if (values.containsKey("sku") && values.containsKey("warehouseId")) {
        return productService.findProductBySku(
            (String) values.get("sku"), 
            (String) values.get("warehouseId")
        );
    }
    throw new IllegalArgumentException("Invalid key fields");
}
```

---

## @external - External Fields

Marks fields that are **owned by another service** but referenced locally.

```graphql
# order-service - extends Product from catalog-service
type Product @key(fields: "id") @extends {
  id: ID! @external           # Owned by catalog-service
  weight: Float! @external    # Owned by catalog-service
  price: Float! @external     # Owned by catalog-service
}
```

---

## @extends - Entity Extension

Indicates that this type **extends** an entity from another service.

```graphql
# order-service extends Product from catalog-service
type Product @key(fields: "id") @extends {
  id: ID! @external
  weight: Float! @external
  
  # New fields added by order-service
  shippingEstimate: String @requires(fields: "weight")
  purchaseCount: Int
}
```

---

## @requires - Field Dependencies

Indicates a field needs **external data** from the owning service.

### Schema

```graphql
# order-service schema
type Product @key(fields: "id") @extends {
  id: ID! @external
  weight: Float! @external
  
  # This field REQUIRES 'weight' from catalog-service
  shippingEstimate: String @requires(fields: "weight")
}
```

### Java Implementation

```java
@DgsData(parentType = "Product", field = "shippingEstimate")
public String shippingEstimate(DgsDataFetchingEnvironment dfe) {
    Map<String, Object> source = dfe.getSource();
    
    // 'weight' is provided by federation gateway from catalog-service
    Object weightObj = source.get("weight");
    if (weightObj == null) {
        return "Unable to calculate";
    }
    
    double weight = ((Number) weightObj).doubleValue();
    return calculateShipping(weight);
}
```

### How It Works

```
Client → Gateway → catalog-service (get weight)
                 → order-service (compute shippingEstimate with weight)
       ← Combined result
```

---

## @provides - Performance Optimization

Tells the gateway that when returning a field, this service can also provide certain fields of a referenced entity.

```graphql
type Order @key(fields: "id") {
  items: [OrderItem!]! @provides(fields: "product { name price }")
}
```

> **Note:** Not implemented in this repo - purely an optimization hint.

---

## @shareable - Shared Fields ✅ IMPLEMENTED

The `@shareable` directive indicates a field can be resolved by **multiple services**.

### Schema - Catalog Service (Owner)

```graphql
# catalog-service/src/main/resources/schema/catalog.graphqls
type Product @key(fields: "id") {
  id: ID!
  name: String!
  price: Float! @shareable    # Can be resolved by multiple services
}
```

### Schema - Order Service (Also Resolves)

```graphql
# order-service/src/main/resources/schema/order.graphqls
type Product @key(fields: "id") @extends {
  id: ID! @external
  price: Float! @shareable    # Order-service also resolves price
}
```

### Java Implementation (Order Service)

```java
// order-service: ProductExtensionFetcher.java
@DgsData(parentType = "Product", field = "price")
public Double price(DgsDataFetchingEnvironment dfe) {
    Map<String, Object> source = dfe.getSource();
    String productId = (String) source.get("id");
    
    // Order-service returns DISCOUNTED price (10% off)
    Double originalPrice = orderService.getProductPrice(productId);
    return originalPrice * 0.9;  // Apply discount
}
```

### Use Cases

| Scenario | Example |
|----------|---------|
| **Dynamic Pricing** | Order context determines price |
| **Customer Discounts** | VIP customers see different prices |
| **Regional Pricing** | Location-based price adjustments |

### Testing

```bash
# Catalog service returns original price (999.0)
curl -X POST http://localhost:8081/graphql \
  -H "Content-Type: application/json" \
  -d '{"query":"{ product(id: \"P1\") { name price } }"}'
# {"data":{"product":{"name":"iPhone 15 Pro","price":999.0}}}

# Order service would return discounted price (899.1)
# (In federated setup, gateway chooses which to use)
```

---

## @override - Field Override ✅ IMPLEMENTED

The `@override` directive lets one service **take over** a field from another service.

### Schema - Catalog Service (Original Owner)

```graphql
# catalog-service schema
type Product @key(fields: "id") {
  id: ID!
  name: String!
  stock: Int!    # Originally owned by catalog
}
```

### Schema - Order Service (Takes Over)

```graphql
# order-service schema  
type Product @key(fields: "id") @extends {
  id: ID! @external
  
  # Order-service TAKES OVER 'stock' from catalog-service
  stock: Int! @override(from: "catalog-service")
}
```

### Java Implementation (Order Service)

```java
// order-service: ProductExtensionFetcher.java
@DgsData(parentType = "Product", field = "stock")
public Integer stock(DgsDataFetchingEnvironment dfe) {
    Map<String, Object> source = dfe.getSource();
    String productId = (String) source.get("id");
    
    // Real-time stock after accounting for orders
    return orderService.getRealTimeStock(productId);
}
```

### Use Cases

| Scenario | Description |
|----------|-------------|
| **Migration** | Gradually move field ownership between services |
| **Real-time Data** | Order-service has accurate stock after orders |
| **Specialization** | Move field to service with better data |

### Data Comparison

| Product | Catalog Stock | Order Stock (Real-time) |
|---------|--------------|-------------------------|
| P1 (iPhone) | 50 | 47 (3 sold) |
| P2 (MacBook) | 25 | 24 (1 sold) |
| P3 (AirPods) | 100 | 99 (1 sold) |

---

## @inaccessible - Hidden Fields ✅ IMPLEMENTED

The `@inaccessible` directive hides fields from the **public API** while keeping them available for internal federation use.

### Schema - Catalog Service

```graphql
# catalog-service schema
type Product @key(fields: "id") {
  id: ID!
  name: String!
  price: Float!
  
  # Hidden from clients but accessible to other services
  internalCostPrice: Float! @inaccessible
  internalSupplierId: String! @inaccessible
}
```

### Schema - User Service

```graphql
# user-service schema
type User @key(fields: "id") {
  id: ID!
  name: String!
  email: String!
  
  # Internal fields - hidden from client API
  internalCreditScore: Int @inaccessible
  internalLoyaltyTier: String @inaccessible
}
```

### Java Implementation

```java
// catalog-service: Product domain
public record Product(
    String id,
    String sku,
    String name,
    double price,
    // @inaccessible fields
    double internalCostPrice,      // Cost for profit calculation
    String internalSupplierId      // Internal supplier reference
) {}
```

### Behavior

| Query Source | Can Access @inaccessible? |
|--------------|---------------------------|
| **External Client** | ❌ No (blocked by gateway) |
| **Other Services** | ✅ Yes (for internal operations) |
| **Standalone Service** | ✅ Yes (no gateway to enforce) |

### Use Cases

| Field | Purpose |
|-------|---------|
| `internalCostPrice` | Calculate profit margins internally |
| `internalSupplierId` | Internal supply chain operations |
| `internalCreditScore` | Risk assessment for order processing |
| `internalLoyaltyTier` | Internal loyalty program logic |

### Testing

```bash
# In standalone mode (no gateway), @inaccessible fields ARE visible
# The federation gateway would block these from external clients

curl -X POST http://localhost:8081/graphql \
  -H "Content-Type: application/json" \
  -d '{"query":"{ products { id name internalCostPrice internalSupplierId } }"}'

# Response (standalone - fields visible):
# {"data":{"products":[
#   {"id":"P1","name":"iPhone 15 Pro","internalCostPrice":750.0,"internalSupplierId":"SUPP-APPLE-001"},
#   ...
# ]}}
```

---

## DGS Framework Annotations

### Annotation Summary

| Annotation | Purpose |
|------------|---------|
| `@DgsComponent` | Marks class as DGS component |
| `@DgsQuery` | Defines Query field resolver |
| `@DgsData` | Defines any field resolver |
| `@DgsEntityFetcher` | Handles federation entity resolution |
| `@DgsDataLoader` | Batch loading (solves N+1) |
| `@InputArgument` | Maps GraphQL arguments |

### @DgsDataLoader Example

```java
@DgsDataLoader(name = "categories")
public class CategoryDataLoader implements BatchLoader<String, Category> {
    
    @Override
    public CompletionStage<List<Category>> load(List<String> keys) {
        // Batch load ALL categories in ONE call
        return CompletableFuture.supplyAsync(() -> 
            productService.findCategoriesByIds(new HashSet<>(keys))
        );
    }
}
```

---

## Service Ownership Summary

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                         FEDERATION 2.0 SERVICE MAP                          │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                             │
│  CATALOG-SERVICE (Port 8081)                                                │
│  ├── OWNS: Product, Category, Warehouse                                    │
│  ├── @shareable: price (also resolved by order-service)                    │
│  └── @inaccessible: internalCostPrice, internalSupplierId                  │
│                                                                             │
│  ORDER-SERVICE (Port 8083)                                                  │
│  ├── OWNS: Order, OrderItem                                                │
│  ├── @extends: Product, User                                               │
│  ├── @requires: shippingEstimate (needs weight)                            │
│  ├── @shareable: price (provides discounted price)                         │
│  └── @override: stock (takes over from catalog-service)                    │
│                                                                             │
│  USER-SERVICE (Port 8082)                                                   │
│  ├── OWNS: User, Address                                                   │
│  ├── @extends: Order                                                       │
│  └── @inaccessible: internalCreditScore, internalLoyaltyTier               │
│                                                                             │
└─────────────────────────────────────────────────────────────────────────────┘
```

---

## Quick Test Commands

```bash
# Test catalog-service (with @inaccessible fields)
curl -X POST http://localhost:8081/graphql \
  -H "Content-Type: application/json" \
  -d '{"query":"{ products { id name price stock internalCostPrice } }"}'

# Test order-service
curl -X POST http://localhost:8083/graphql \
  -H "Content-Type: application/json" \
  -d '{"query":"{ orders { id status items { productId } } }"}'

# Test user-service (with @inaccessible fields)
curl -X POST http://localhost:8082/graphql \
  -H "Content-Type: application/json" \
  -d '{"query":"{ users { id name email internalCreditScore internalLoyaltyTier } }"}'
```

---

## Important Notes

1. **Federation Gateway**: For full cross-service resolution and `@inaccessible` enforcement, you need Apollo Router or similar.

2. **Standalone Mode**: Without a gateway, `@inaccessible` fields ARE still queryable (no gateway to block them).

3. **DGS 9.x**: Required for Federation 2.0 features (`@shareable`, `@override`, `@inaccessible`).

4. **This Repository**: Demonstrates all Federation 2.0 patterns. Each service works standalone; full federation requires a gateway.
