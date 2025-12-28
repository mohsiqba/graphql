# GraphQL Queries Guide

Complete guide to all queries available in this federated GraphQL system.

## Table of Contents

1. [Quick Start](#quick-start)
2. [Catalog Service Queries](#catalog-service-queries)
3. [User Service Queries](#user-service-queries)
4. [Order Service Queries](#order-service-queries)
5. [All Features Working](#-all-features-working)

---

## Quick Start

### With Docker (Apollo Gateway) ✅ Recommended

```bash
# Verify Docker is running
docker --version && docker ps

# Build and start
mvn clean package -DskipTests
docker-compose up --build

# Access Apollo Sandbox
open http://localhost:4000
```

### Without Docker (Individual Services)

```bash
# Build
mvn clean package -DskipTests

# Start services
java -jar catalog-service/target/catalog-service-1.0.0.jar --server.port=8081 &
java -jar user-service/target/user-service-1.0.0.jar --server.port=8082 &
java -jar order-service/target/order-service-1.0.0.jar --server.port=8083 &

# Access GraphiQL
open http://localhost:8081/graphiql   # Catalog
open http://localhost:8082/graphiql   # User
open http://localhost:8083/graphiql   # Order
```

### Endpoints

| Service | With Docker | Without Docker |
|---------|-------------|----------------|
| **Apollo Gateway** | http://localhost:4000 | N/A |
| **Catalog** | http://localhost:8081/graphiql | http://localhost:8081/graphiql |
| **User** | http://localhost:8082/graphiql | http://localhost:8082/graphiql |
| **Order** | http://localhost:8083/graphiql | http://localhost:8083/graphiql |

> **Note:** Apollo Gateway endpoint is `/` not `/graphql`

---

## Catalog Service Queries

### 1. Get All Products

```graphql
query GetAllProducts {
  products {
    id
    sku
    warehouseId
    name
    description
    price
    weight
    stock
  }
}
```

**cURL:**
```bash
curl -s http://localhost:4000/ -X POST \
  -H "Content-Type: application/json" \
  -d '{"query":"{ products { id sku name price weight stock } }"}'
```

**Response:**
```json
{
  "data": {
    "products": [
      {
        "id": "P1",
        "sku": "SKU001",
        "name": "iPhone 15 Pro",
        "price": 999.0,
        "weight": 0.2,
        "stock": 50
      },
      {
        "id": "P2",
        "sku": "SKU002",
        "name": "MacBook Pro 14",
        "price": 1999.0,
        "weight": 1.6,
        "stock": 25
      }
    ]
  }
}
```

---

### 2. Get Product by ID

```graphql
query GetProductById {
  product(id: "P1") {
    id
    name
    price
    stock
    description
  }
}
```

**cURL:**
```bash
curl -s http://localhost:4000/ -X POST \
  -H "Content-Type: application/json" \
  -d '{"query":"{ product(id: \"P1\") { id name price stock } }"}'
```

**Response:**
```json
{
  "data": {
    "product": {
      "id": "P1",
      "name": "iPhone 15 Pro",
      "price": 999.0,
      "stock": 50
    }
  }
}
```

---

### 3. Get Product by Composite Key

```graphql
query GetProductBySku {
  productBySku(sku: "SKU001", warehouseId: "WH1") {
    id
    name
    price
    stock
    warehouseId
  }
}
```

**Explanation:** Uses composite key (`sku` + `warehouseId`) - same SKU can exist in different warehouses.

**cURL:**
```bash
curl -s http://localhost:4000/ -X POST \
  -H "Content-Type: application/json" \
  -d '{"query":"{ productBySku(sku: \"SKU001\", warehouseId: \"WH1\") { id name stock } }"}'
```

**Response:**
```json
{
  "data": {
    "productBySku": {
      "id": "P1",
      "name": "iPhone 15 Pro",
      "stock": 50
    }
  }
}
```

---

### 4. Get Products with Categories

```graphql
query GetProductsWithCategories {
  products {
    id
    name
    price
    category {
      id
      name
      description
    }
  }
}
```

**cURL:**
```bash
curl -s http://localhost:4000/ -X POST \
  -H "Content-Type: application/json" \
  -d '{"query":"{ products { id name category { id name } } }"}'
```

**Response:**
```json
{
  "data": {
    "products": [
      {
        "id": "P1",
        "name": "iPhone 15 Pro",
        "category": {
          "id": "CAT1",
          "name": "Electronics"
        }
      },
      {
        "id": "P3",
        "name": "AirPods Pro",
        "category": {
          "id": "CAT2",
          "name": "Accessories"
        }
      }
    ]
  }
}
```

---

### 5. Get All Categories

```graphql
query GetAllCategories {
  categories {
    id
    name
    description
  }
}
```

**cURL:**
```bash
curl -s http://localhost:4000/ -X POST \
  -H "Content-Type: application/json" \
  -d '{"query":"{ categories { id name description } }"}'
```

**Response:**
```json
{
  "data": {
    "categories": [
      { "id": "CAT1", "name": "Electronics", "description": "Electronic devices" },
      { "id": "CAT2", "name": "Accessories", "description": "Device accessories" },
      { "id": "CAT3", "name": "Wearables", "description": "Wearable technology" }
    ]
  }
}
```

---

### 6. Get Category with Products

```graphql
query GetCategoryWithProducts {
  category(id: "CAT1") {
    id
    name
    products {
      id
      name
      price
    }
  }
}
```

**cURL:**
```bash
curl -s http://localhost:4000/ -X POST \
  -H "Content-Type: application/json" \
  -d '{"query":"{ category(id: \"CAT1\") { id name products { id name price } } }"}'
```

**Response:**
```json
{
  "data": {
    "category": {
      "id": "CAT1",
      "name": "Electronics",
      "products": [
        { "id": "P1", "name": "iPhone 15 Pro", "price": 999.0 },
        { "id": "P2", "name": "MacBook Pro 14", "price": 1999.0 }
      ]
    }
  }
}
```

---

## User Service Queries

### 7. Get All Users

```graphql
query GetAllUsers {
  users {
    id
    email
    name
    phone
    isActive
    createdAt
  }
}
```

**cURL:**
```bash
curl -s http://localhost:4000/ -X POST \
  -H "Content-Type: application/json" \
  -d '{"query":"{ users { id name email phone isActive } }"}'
```

**Response:**
```json
{
  "data": {
    "users": [
      {
        "id": "U1",
        "name": "Alice Johnson",
        "email": "alice@example.com",
        "phone": "+1-555-0101",
        "isActive": true
      },
      {
        "id": "U2",
        "name": "Bob Smith",
        "email": "bob@example.com",
        "phone": "+1-555-0102",
        "isActive": true
      }
    ]
  }
}
```

---

### 8. Get User by ID with Address

```graphql
query GetUserById {
  user(id: "U1") {
    id
    name
    email
    phone
    address {
      street
      city
      state
      zipCode
      country
    }
  }
}
```

**cURL:**
```bash
curl -s http://localhost:4000/ -X POST \
  -H "Content-Type: application/json" \
  -d '{"query":"{ user(id: \"U1\") { id name email address { city state } } }"}'
```

**Response:**
```json
{
  "data": {
    "user": {
      "id": "U1",
      "name": "Alice Johnson",
      "email": "alice@example.com",
      "address": {
        "city": "New York",
        "state": "NY"
      }
    }
  }
}
```

---

### 9. Get User by Email

```graphql
query GetUserByEmail {
  userByEmail(email: "alice@example.com") {
    id
    name
    phone
    address {
      city
      state
    }
  }
}
```

**cURL:**
```bash
curl -s http://localhost:4000/ -X POST \
  -H "Content-Type: application/json" \
  -d '{"query":"{ userByEmail(email: \"alice@example.com\") { id name } }"}'
```

**Response:**
```json
{
  "data": {
    "userByEmail": {
      "id": "U1",
      "name": "Alice Johnson"
    }
  }
}
```

---

## Order Service Queries

### 10. Get All Orders

```graphql
query GetAllOrders {
  orders {
    id
    userId
    status
    totalAmount
    createdAt
  }
}
```

**cURL:**
```bash
curl -s http://localhost:4000/ -X POST \
  -H "Content-Type: application/json" \
  -d '{"query":"{ orders { id userId status totalAmount createdAt } }"}'
```

**Response:**
```json
{
  "data": {
    "orders": [
      {
        "id": "ORD-001",
        "userId": "U1",
        "status": "SHIPPED",
        "totalAmount": 2247.0,
        "createdAt": "2024-01-15T10:30:00Z"
      },
      {
        "id": "ORD-002",
        "userId": "U2",
        "status": "DELIVERED",
        "totalAmount": 1999.0,
        "createdAt": "2024-01-10T14:00:00Z"
      }
    ]
  }
}
```

---

### 11. Get Order by ID with Items

```graphql
query GetOrderById {
  order(id: "ORD-001") {
    id
    status
    totalAmount
    createdAt
    items {
      id
      productId
      sku
      warehouseId
      quantity
      unitPrice
    }
  }
}
```

**cURL:**
```bash
curl -s http://localhost:4000/ -X POST \
  -H "Content-Type: application/json" \
  -d '{"query":"{ order(id: \"ORD-001\") { id status totalAmount items { productId quantity unitPrice } } }"}'
```

**Response:**
```json
{
  "data": {
    "order": {
      "id": "ORD-001",
      "status": "SHIPPED",
      "totalAmount": 2247.0,
      "items": [
        {
          "productId": "P1",
          "quantity": 2,
          "unitPrice": 999.0
        },
        {
          "productId": "P3",
          "quantity": 1,
          "unitPrice": 249.0
        }
      ]
    }
  }
}
```

---

### 12. Get Orders by User

```graphql
query GetOrdersByUser {
  ordersByUser(userId: "U1") {
    id
    status
    totalAmount
    items {
      productId
      quantity
    }
  }
}
```

**cURL:**
```bash
curl -s http://localhost:4000/ -X POST \
  -H "Content-Type: application/json" \
  -d '{"query":"{ ordersByUser(userId: \"U1\") { id status totalAmount } }"}'
```

**Response:**
```json
{
  "data": {
    "ordersByUser": [
      {
        "id": "ORD-001",
        "status": "SHIPPED",
        "totalAmount": 2247.0
      },
      {
        "id": "ORD-003",
        "status": "PENDING",
        "totalAmount": 1798.0
      }
    ]
  }
}
```

---

## ✅ All Features Working

All federation features have been tested and verified working with DGS 9.x and Apollo Gateway (Node.js):

| Feature | Schema | Runtime | Notes |
|---------|--------|---------|-------|
| `@key` (simple) | ✅ | ✅ | Entity identity by single field |
| `@key` (composite) | ✅ | ✅ | Entity identity by multiple fields (sku + warehouseId) |
| `@key` (multiple) | ✅ | ✅ | Alternative lookup keys (id OR code) |
| `@extends` | ✅ | ✅ | Extend entities across services |
| `@external` | ✅ | ✅ | Reference fields from other services |
| `@requires` | ✅ | ✅ | shippingEstimate uses weight from catalog |
| `@shareable` | ✅ | ✅ | Product.price resolvable by both services |
| `@override` | ✅ | ✅ | stock overridden by order-service |
| `@inaccessible` | ✅ | ✅ | internalCostPrice hidden from clients |

### Key Implementation Details

1. **Apollo Gateway (Node.js):** Uses `IntrospectAndCompose` to automatically build the supergraph
2. **Entity Fetchers:** Each service with extended types must have proper `@DgsEntityFetcher` implementations
3. **Domain Classes:** Use domain classes (not Maps) for entity fetcher returns to ensure proper type resolution

---

## Quick Reference

### All Available Queries

| Query | Service | Description |
|-------|---------|-------------|
| `products` | Catalog | Get all products |
| `product(id)` | Catalog | Get product by ID |
| `productBySku(sku, warehouseId)` | Catalog | Get by composite key |
| `categories` | Catalog | Get all categories |
| `category(id)` | Catalog | Get category by ID |
| `users` | User | Get all active users |
| `user(id)` | User | Get user by ID |
| `userByEmail(email)` | User | Get user by email |
| `orders` | Order | Get all orders |
| `order(id)` | Order | Get order by ID |
| `ordersByUser(userId)` | Order | Get orders for user |

### cURL Template

```bash
# Apollo Router (Docker)
curl -s http://localhost:4000/ -X POST \
  -H "Content-Type: application/json" \
  -d '{"query":"YOUR_QUERY_HERE"}'

# Individual Service
curl -s http://localhost:8081/graphql -X POST \
  -H "Content-Type: application/json" \
  -d '{"query":"YOUR_QUERY_HERE"}'
```
