# GraphQL Federation Learning Repository

A comprehensive learning repository demonstrating **GraphQL Federation** concepts using **Netflix DGS Framework** with Spring Boot.

## 📋 Table of Contents

- [Overview](#overview)
- [Architecture](#architecture)
- [Getting Started](#getting-started)
- [Docker Federation Setup](#-docker-federation-setup)
- [Services](#services)
- [Gateway Service](#gateway-service)
- [GraphQL Concepts](#graphql-concepts)
  - [Schema Definition](#1-schema-definition)
  - [Data Fetchers](#2-data-fetchers)
  - [DataLoaders](#3-dataloaders---solving-n1-problem)
  - [Federation Directives](#4-federation-directives)
  - [Entity Resolution](#5-entity-resolution)
  - [Gateway Pattern](#6-gateway-pattern)
- [Example Queries](#example-queries)
- [Project Structure](#project-structure)
- [Key Learning Points](#key-learning-points)

---

## Overview

This repository demonstrates a **microservices architecture** using GraphQL Federation. Each service owns specific domain entities and exposes them via GraphQL. Services can reference entities from other services, enabling a unified graph across the entire system.

### Technologies Used

| Technology | Version | Purpose |
|------------|---------|---------|
| Java | 21 | Runtime |
| Spring Boot | 3.2.5 | Application framework |
| Netflix DGS | 9.1.2 | GraphQL framework (Federation 2.0) |
| Maven | 3.x | Build tool |

---

## Architecture

### System Overview

```mermaid
flowchart TB
    subgraph Clients
        Web[Web App]
        Mobile[Mobile App]
        GraphiQL[GraphiQL IDE]
    end

    subgraph Gateway["🌐 Gateway Service :8080"]
        GW[Unified GraphQL API]
        Agg[Data Aggregation]
        Del[Query Delegation]
    end

    subgraph Subgraphs["Subgraph Services"]
        subgraph Catalog["📦 Catalog :8081"]
            Product[Product]
            Category[Category]
            Warehouse[Warehouse]
        end
        
        subgraph Order["🛒 Order :8083"]
            OrderType[Order]
            OrderItem[OrderItem]
        end
        
        subgraph User["👤 User :8082"]
            UserType[User]
            Address[Address]
        end
    end

    Web --> GW
    Mobile --> GW
    GraphiQL --> GW
    
    GW --> Del
    GW --> Agg
    
    Del -->|HTTP/GraphQL| Catalog
    Del -->|HTTP/GraphQL| Order
    Del -->|HTTP/GraphQL| User
    
    Order -.->|extends| Product
    Order -.->|extends| UserType
    User -.->|extends| OrderType
```

### Service Communication Flow

```mermaid
sequenceDiagram
    participant C as Client
    participant G as Gateway :8080
    participant Cat as Catalog :8081
    participant Ord as Order :8083
    participant Usr as User :8082

    C->>G: query { orderWithDetails(id: "ORD-001") }
    
    G->>Ord: query { order(id: "ORD-001") }
    Ord-->>G: Order { id, userId, items }
    
    G->>Usr: query { user(id: "1") }
    Usr-->>G: User { name, email, address }
    
    G->>Cat: query { product(sku, warehouseId) }
    Cat-->>G: Product { name, price, stock }
    
    G-->>C: Combined OrderWithDetails Response
```

### Entity Ownership & Federation

```mermaid
erDiagram
    CATALOG_SERVICE ||--o{ PRODUCT : owns
    CATALOG_SERVICE ||--o{ CATEGORY : owns
    CATALOG_SERVICE ||--o{ WAREHOUSE : owns
    
    ORDER_SERVICE ||--o{ ORDER : owns
    ORDER_SERVICE ||--o{ ORDER_ITEM : owns
    ORDER_SERVICE }o--|| PRODUCT : "extends"
    ORDER_SERVICE }o--|| USER : "extends"
    
    USER_SERVICE ||--o{ USER : owns
    USER_SERVICE ||--o{ ADDRESS : owns
    USER_SERVICE }o--|| ORDER : "extends"
    
    PRODUCT {
        string sku PK
        string warehouseId PK
        string name
        float price
        int stock
    }
    
    ORDER {
        string id PK
        string userId FK
        float totalAmount
        string status
    }
    
    USER {
        string id PK
        string name
        string email
    }
```

### DataLoader - N+1 Problem Solution

```mermaid
flowchart LR
    subgraph Without_DataLoader["❌ Without DataLoader (N+1)"]
        Q1[Query Products] --> P1[Product 1]
        Q1 --> P2[Product 2]
        Q1 --> P3[Product 3]
        P1 --> C1[Get Category 1]
        P2 --> C2[Get Category 2]
        P3 --> C3[Get Category 3]
    end
    
    subgraph With_DataLoader["✅ With DataLoader (Batched)"]
        Q2[Query Products] --> PA[All Products]
        PA --> Batch[Batch: Get Categories 1,2,3]
        Batch --> CA[All Categories]
    end
```

### Gateway Query Flow

```mermaid
flowchart TD
    subgraph Client
        Query["query { dashboard }"]
    end
    
    subgraph Gateway["Gateway :8080"]
        Fetch[AggregationFetcher]
    end
    
    subgraph Services
        CatS["Catalog Service"]
        UsrS["User Service"]
        OrdS["Order Service"]
    end
    
    Query --> Fetch
    
    Fetch -->|"products query"| CatS
    Fetch -->|"users query"| UsrS
    Fetch -->|"orders query"| OrdS
    
    CatS -->|products data| Fetch
    UsrS -->|users data| Fetch
    OrdS -->|orders data| Fetch
    
    Fetch -->|"Combined Dashboard"| Query
```

### Service Responsibilities

| Service | Port | Purpose |
|---------|------|---------|
| **Gateway** | 8080 | Single entry point, aggregates data from all services |
| **Catalog** | 8081 | Owns Product, Category, Warehouse |
| **User** | 8082 | Owns User, Address |
| **Order** | 8083 | Owns Order, OrderItem; Extends Product, Category, User |

---

## Getting Started

### Prerequisites

- Java 21+
- Maven 3.x

### Build the Project

```bash
# Clone and navigate to the project
cd graphql

# Build all services
mvn clean install -DskipTests
```

### Run the Services

Open **four** terminal windows:

```bash
# Terminal 1 - Catalog Service
cd catalog-service
mvn spring-boot:run

# Terminal 2 - User Service
cd user-service
mvn spring-boot:run

# Terminal 3 - Order Service
cd order-service
mvn spring-boot:run

# Terminal 4 - Gateway (after other services are running)
cd gateway
mvn spring-boot:run
```

### Access GraphiQL

| Service | GraphiQL URL | Description |
|---------|--------------|-------------|
| **Gateway** | http://localhost:8080/graphiql | **Start here!** Unified API |
| Catalog | http://localhost:8081/graphiql | Direct access to products |
| User | http://localhost:8082/graphiql | Direct access to users |
| Order | http://localhost:8083/graphiql | Direct access to orders |

---

## 🐳 Docker Federation Setup

For a **true federated** setup with Apollo Gateway, use Docker Compose.

> ⚠️ **Requires Docker Desktop** to be installed and running!

### ✅ All Federation Features Working

| Feature | Status | Example |
|---------|--------|---------|
| `@key` | ✅ | Single, composite, and multiple keys |
| `@external` | ✅ | Reference fields from other services |
| `@extends` | ✅ | Product, User, Order extensions |
| `@requires` | ✅ | shippingEstimate uses weight |
| `@shareable` | ✅ | Product.price resolvable by both services |
| `@override` | ✅ | stock overridden by order-service |
| `@inaccessible` | ✅ | internalCostPrice hidden from clients |

### Quick Start

```bash
# 1. Verify Docker is running
docker --version && docker ps

# 2. Build services
mvn clean package -DskipTests

# 3. Start all services + Apollo Gateway
docker-compose up --build

# 4. Wait for healthy status (30-60 seconds)
docker-compose ps

# 5. Access Apollo Sandbox
open http://localhost:4000
```

### Without Docker (Individual Services Only)

```bash
# Start services locally
java -jar catalog-service/target/catalog-service-1.0.0.jar --server.port=8081 &
java -jar user-service/target/user-service-1.0.0.jar --server.port=8082 &
java -jar order-service/target/order-service-1.0.0.jar --server.port=8083 &

# Access GraphiQL
open http://localhost:8081/graphiql   # Catalog
open http://localhost:8082/graphiql   # User
open http://localhost:8083/graphiql   # Order
```

### Architecture with Apollo Gateway

```mermaid
flowchart TB
    Client[Client Application]
    
    subgraph Docker["Docker Compose Environment"]
        Gateway["Apollo Gateway :4000<br/>Node.js Federation Gateway"]
        
        subgraph Services["Subgraph Services"]
            Catalog["Catalog :8081"]
            User["User :8082"]
            Order["Order :8083"]
        end
    end
    
    Client --> Gateway
    Gateway --> Catalog
    Gateway --> User
    Gateway --> Order
```

### Federation Features

| Feature | Without Gateway | With Apollo Gateway | Status |
|---------|----------------|---------------------|--------|
| Single-service queries | ✅ Works | ✅ Works | ✅ Tested |
| @key (single/composite/multiple) | ✅ Works | ✅ Works | ✅ Tested |
| @inaccessible | N/A | ✅ Hidden from clients | ✅ Works |
| @requires (cross-service) | ❌ Manual | ✅ Works | ✅ Tested |
| @shareable (cross-service) | ❌ Manual | ✅ Works | ✅ Tested |
| @override (cross-service) | ❌ Manual | ✅ Works | ✅ Tested |

> **✅ All features verified working** with DGS 9.1.2 and Apollo Gateway (Node.js). See [DOCKER_FEDERATION.md](./docs/DOCKER_FEDERATION.md) for setup.

### Example Federated Query

```graphql
# Query across ALL services in one request
query CompleteOrderInfo {
  orders {
    id
    status
    user {                   # From user-service
      name
      email
    }
    items {
      product {              # From catalog-service
        name
        price
        shippingEstimate     # Computed in order-service (@requires weight)
      }
    }
    isPremiumUserOrder       # From user-service (extends Order)
  }
}
```

📚 **Full Docker Documentation:** [docs/DOCKER_FEDERATION.md](./docs/DOCKER_FEDERATION.md)

📖 **Complete Queries Guide:** [docs/QUERIES_GUIDE.md](./docs/QUERIES_GUIDE.md) - 24 example queries with explanations

---

## Services

### Catalog Service (Port 8081)

**Entities owned:**

```graphql
type Product @key(fields: "sku warehouseId") {
  sku: String!
  warehouseId: String!
  name: String!
  price: Float!
  stock: Int!
  category: Category
  weight: Float @shareable
}

type Category @key(fields: "id") {
  id: ID!
  name: String!
  description: String
}

type Warehouse @key(fields: "id") @key(fields: "code") {
  id: ID!
  code: String!
  name: String!
  location: String!
}
```

**Key Features:**
- Composite key (`sku` + `warehouseId`)
- Multiple keys on Warehouse (`id` OR `code`)
- DataLoader for batch loading categories

---

### Order Service (Port 8083)

**Entities owned:**

```graphql
type Order @key(fields: "id") {
  id: ID!
  userId: String!
  items: [OrderItem!]!
  totalAmount: Float!
  status: OrderStatus!
  user: User           # Reference to User service
}

type OrderItem {
  sku: String!
  warehouseId: String!
  quantity: Int!
  unitPrice: Float!
  product: Product     # Reference to Catalog service
}
```

**Extended entities:**

```graphql
type Product @key(fields: "sku warehouseId") @extends {
  sku: String! @external
  warehouseId: String! @external
  weight: Float @external
  shippingEstimate: String @requires(fields: "weight")  # Computed field
  purchaseCount: Int                                     # Added field
}
```

**Key Features:**
- Cross-service entity references
- `@requires` directive for computed fields
- Extending entities from other services

---

### User Service (Port 8082)

**Entities owned:**

```graphql
type User @key(fields: "id") {
  id: ID!
  name: String!
  email: String!
  address: Address
  recentOrders: [Order!]  # Reference to Order service
}

type Address {
  street: String!
  city: String!
  country: String!
  postalCode: String!
}
```

---

## Gateway Service

The Gateway (Port 8080) is the **single entry point** for clients. It demonstrates key gateway patterns:

### Why Use a Gateway?

| Benefit | Description |
|---------|-------------|
| **Unified API** | Clients interact with ONE endpoint instead of multiple services |
| **Aggregation** | Combine data from multiple services in a single query |
| **Abstraction** | Hide internal service structure from clients |
| **BFF Pattern** | Backend-For-Frontend - tailor responses to client needs |

### Gateway Features

#### 1. Query Delegation

The gateway delegates queries to the appropriate subgraph service:

```java
@DgsQuery
public List<Map<String, Object>> products() {
    String query = "query { products { sku name price } }";
    return graphQLClient.executeAndGetList(
        config.getCatalogUrl(),  // http://localhost:8081/graphql
        query, 
        "products"
    );
}
```

#### 2. Data Aggregation (Dashboard)

Combine data from ALL services in one query:

```graphql
query {
  dashboard {
    totalProducts   # From Catalog Service
    totalUsers      # From User Service
    totalOrders     # From Order Service
    recentOrders {
      id
      status
    }
  }
}
```

#### 3. Data Enrichment (OrderWithDetails)

Enrich an order with customer and product data:

```graphql
query {
  orderWithDetails(orderId: "ORD-001") {
    order {
      id
      totalAmount
      status
    }
    customer {
      name
      email
      address { city country }
    }
    itemsWithProducts {
      quantity
      product {
        name
        price
      }
    }
  }
}
```

This single query:
1. Fetches order from Order Service
2. Fetches customer from User Service  
3. Fetches products from Catalog Service
4. Combines everything into one response

### Gateway vs Apollo Gateway (Docker)

| Aspect | This Gateway | Apollo Gateway (Docker) |
|--------|--------------|-------------------------|
| Type | Custom Spring Boot app | Apollo Gateway (Node.js) |
| Schema | Manual duplication | Automatic schema composition |
| Performance | Good for learning | Production-grade |
| Flexibility | Full control | Convention-based |
| Use Case | Learning, BFF pattern | Production federation |

---

## GraphQL Concepts

### 1. Schema Definition

GraphQL schemas define types and their relationships:

```graphql
# Scalar types
name: String!     # ! means non-nullable
price: Float
stock: Int
active: Boolean
id: ID

# Object types
type Product {
  sku: String!
  name: String!
}

# Enums
enum OrderStatus {
  PENDING
  SHIPPED
  DELIVERED
}

# Input types (for mutations)
input CreateProductInput {
  name: String!
  price: Float!
}
```

---

### 2. Data Fetchers

```mermaid
flowchart TD
    subgraph DGS_Annotations["DGS Annotation Hierarchy"]
        Component["@DgsComponent
        (marks class as DGS fetcher)"]
        
        Component --> Query["@DgsQuery
        Query field resolver"]
        Component --> Data["@DgsData
        Any field resolver"]
        Component --> Entity["@DgsEntityFetcher
        Federation entity resolver"]
        Component --> Loader["@DgsDataLoader
        Batch data loading"]
    end
    
    subgraph Example["Usage Example"]
        QueryEx["@DgsQuery
        products()"]
        DataEx["@DgsData(parentType='Product', field='category')
        category()"]
        EntityEx["@DgsEntityFetcher(name='Product')
        resolveProduct()"]
    end
    
    Query --> QueryEx
    Data --> DataEx
    Entity --> EntityEx
```

DGS uses annotations to map GraphQL fields to Java methods:

#### `@DgsQuery` - Query Field Resolvers

```java
@DgsComponent
public class ProductQueryFetcher {

    @DgsQuery
    public List<Product> products() {
        return productService.findAll();
    }

    @DgsQuery
    public Product product(@InputArgument String sku, @InputArgument String warehouseId) {
        return productService.find(sku, warehouseId);
    }
}
```

#### `@DgsData` - Field Resolvers for Any Type

```java
@DgsData(parentType = "Product", field = "category")
public CompletableFuture<Category> category(DgsDataFetchingEnvironment dfe) {
    Product product = dfe.getSource();  // Get parent object
    DataLoader<String, Category> loader = dfe.getDataLoader("categories");
    return loader.load(product.categoryId());
}
```

#### `@DgsEntityFetcher` - Federation Entity Resolution

```java
@DgsEntityFetcher(name = "Product")
public Product resolveProduct(Map<String, Object> values) {
    String sku = (String) values.get("sku");
    String warehouseId = (String) values.get("warehouseId");
    return productService.find(sku, warehouseId);
}
```

---

### 3. DataLoaders - Solving N+1 Problem

**The Problem:**
```
Query: { products { name category { name } } }

Without DataLoader (N+1):
  1 query: Get all products (returns 100 products)
  100 queries: Get category for each product (one by one!)
  = 101 total database calls
```

**The Solution:**
```
With DataLoader:
  1 query: Get all products
  1 query: Get ALL categories in one batch
  = 2 total database calls
```

**Implementation:**

```java
@DgsDataLoader(name = "categories")
public class CategoryDataLoader implements MappedBatchLoader<String, Category> {

    @Override
    public CompletionStage<Map<String, Category>> load(Set<String> categoryIds) {
        // This is called ONCE with ALL category IDs collected during the request
        return CompletableFuture.supplyAsync(() -> 
            productService.findCategoriesByIds(categoryIds)
        );
    }
}
```

**DataLoader Types:**

| Type | Key → Value | Use Case |
|------|-------------|----------|
| `BatchLoader<K, V>` | List → List (same order) | All keys will have values |
| `MappedBatchLoader<K, V>` | Set → Map | Some keys may not have values |

---

### 4. Federation Directives

```mermaid
flowchart LR
    subgraph CatalogService["Catalog Service (Owner)"]
        Product["type Product @key(fields: 'sku warehouseId')
        ━━━━━━━━━━━━━━━
        sku: String!
        warehouseId: String!
        name: String!
        price: Float!
        weight: Float @shareable"]
    end
    
    subgraph OrderService["Order Service (Extends)"]
        ProductExt["type Product @extends
        ━━━━━━━━━━━━━━━
        sku: String! @external
        warehouseId: String! @external
        weight: Float @external
        ━━━━━━━━━━━━━━━
        shippingEstimate: String
          @requires(fields: 'weight')
        purchaseCount: Int"]
    end
    
    Product -.->|"Federation"| ProductExt
```

| Directive | Purpose | Example |
|-----------|---------|---------|
| `@key` | Defines entity identity (primary key) | `type Product @key(fields: "sku warehouseId")` |
| `@extends` | Extend an entity owned by another service | `type Product @extends` |
| `@external` | Field is defined in another service | `sku: String! @external` |
| `@requires` | Field needs other fields to compute | `shippingEstimate @requires(fields: "weight")` |
| `@provides` | Service provides fields of another entity | `user: User @provides(fields: "name")` |
| `@shareable` | Field can be resolved by multiple services | `weight: Float @shareable` |
| `@override` | Override another service's field | `price: Float @override(from: "catalog")` |
| `@inaccessible` | Hide field from clients | `internalId: String @inaccessible` |

> 📚 **Detailed Documentation:** See [FEDERATION_ANNOTATIONS.md](./docs/FEDERATION_ANNOTATIONS.md) for in-depth explanations with code examples.

#### Composite Key (Multiple Fields)

```graphql
# Product is identified by BOTH sku AND warehouseId
type Product @key(fields: "sku warehouseId") {
  sku: String!
  warehouseId: String!
  name: String!
}
```

```java
@DgsEntityFetcher(name = "Product")
public Product resolveProduct(Map<String, Object> values) {
    String sku = (String) values.get("sku");
    String warehouseId = (String) values.get("warehouseId");
    return service.find(sku, warehouseId);
}
```

#### Multiple Keys (Alternative Lookups)

```graphql
# Warehouse can be looked up by id OR code
type Warehouse @key(fields: "id") @key(fields: "code") {
  id: ID!
  code: String!
}
```

```java
@DgsEntityFetcher(name = "Warehouse")
public Warehouse resolveWarehouse(Map<String, Object> values) {
    if (values.containsKey("id")) {
        return service.findById((String) values.get("id"));
    } else if (values.containsKey("code")) {
        return service.findByCode((String) values.get("code"));
    }
    throw new IllegalArgumentException("Warehouse requires 'id' or 'code'");
}
```

#### @requires - Computed Fields

```graphql
# order.graphqls
type Product @extends {
  weight: Float @external    # Fetch from catalog-service first
  shippingEstimate: String @requires(fields: "weight")  # Then compute this
}
```

```java
@DgsData(parentType = "Product", field = "shippingEstimate")
public String shippingEstimate(DataFetchingEnvironment env) {
    Map<String, Object> product = env.getSource();
    double weight = ((Number) product.get("weight")).doubleValue();
    
    if (weight < 1.0) return "2-3 business days";
    return "5-7 business days (heavy item)";
}
```

---

### 5. Entity Resolution

When one service references an entity from another service, it returns a **representation** (reference):

```java
// order-service referencing Product from catalog-service
@DgsData(parentType = "OrderItem", field = "product")
public Map<String, Object> productReference(DataFetchingEnvironment env) {
    OrderItem item = env.getSource();
    
    // Return representation with __typename and @key fields
    return Map.of(
        "__typename", "Product",
        "sku", item.sku(),
        "warehouseId", item.warehouseId()
    );
}
```

The Federation Gateway uses this representation to fetch the full entity from the owning service.

---

### 6. Gateway Pattern

The Gateway pattern provides a single entry point that aggregates data from multiple services.

#### GraphQL Client for Subgraph Communication

```java
@Component
public class GraphQLClient {

    private final WebClient webClient;

    public Map<String, Object> execute(String url, String query, Map<String, Object> variables) {
        Map<String, Object> requestBody = Map.of(
            "query", query,
            "variables", variables != null ? variables : Map.of()
        );

        return webClient.post()
            .uri(url)
            .header("Content-Type", "application/json")
            .bodyValue(requestBody)
            .retrieve()
            .bodyToMono(Map.class)
            .block();
    }
}
```

#### Aggregation Fetcher

```java
@DgsQuery
public Map<String, Object> dashboard() {
    // Fetch from ALL services
    List<Map<String, Object>> products = graphQLClient.executeAndGetList(
        config.getCatalogUrl(), "query { products { sku name } }", "products");
    
    List<Map<String, Object>> users = graphQLClient.executeAndGetList(
        config.getUserUrl(), "query { users { id name } }", "users");
    
    List<Map<String, Object>> orders = graphQLClient.executeAndGetList(
        config.getOrderUrl(), "query { orders { id status } }", "orders");

    // Combine into dashboard response
    return Map.of(
        "totalProducts", products.size(),
        "totalUsers", users.size(),
        "totalOrders", orders.size(),
        "recentOrders", orders.stream().limit(3).toList()
    );
}
```

---

## Example Queries

> 📖 **Complete Guide:** See [docs/QUERIES_GUIDE.md](./docs/QUERIES_GUIDE.md) for **24 detailed query examples** with explanations and expected responses.

### Quick Reference - All Available Queries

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

### Federated Fields (via Apollo Gateway)

| Field | Source Service | Notes |
|-------|---------------|-------|
| `Product.shippingEstimate` | order-service | @requires weight |
| `Product.purchaseCount` | order-service | Order statistics |
| `Product.stock` | order-service | @override from catalog |
| `User.totalOrders` | order-service | Order statistics |
| `User.totalSpent` | order-service | Order statistics |
| `Order.isPremiumUserOrder` | user-service | User info |
| `Order.shippingAddress` | user-service | User info |

---

### Gateway Service (Recommended - Start Here!)

The Gateway provides access to ALL data through a single endpoint.

```graphql
# Get dashboard with data from ALL services
query {
  dashboard {
    totalProducts
    totalUsers
    totalOrders
    recentOrders {
      id
      status
      totalAmount
    }
    topProducts {
      sku
      name
      price
    }
  }
}

# Get order with full customer and product details
query {
  orderWithDetails(orderId: "ORD-001") {
    order {
      id
      totalAmount
      status
    }
    customer {
      name
      email
      address {
        city
        country
      }
    }
    itemsWithProducts {
      quantity
      unitPrice
      product {
        name
        price
        stock
      }
    }
  }
}

# Access any service's data through the gateway
query {
  products { sku name price }
  users { id name email }
  orders { id status totalAmount }
}
```

---

### Catalog Service

```graphql
# Get all products with their categories (DataLoader in action)
query {
  products {
    sku
    warehouseId
    name
    price
    stock
    weight
    category {
      id
      name
      description
    }
  }
}

# Get specific product by composite key
query {
  product(sku: "SKU1", warehouseId: "W1") {
    name
    price
    stock
  }
}

# Get all categories
query {
  categories {
    id
    name
    description
  }
}
```

### User Service

```graphql
# Get all users with addresses
query {
  users {
    id
    name
    email
    address {
      street
      city
      country
      postalCode
    }
  }
}

# Get specific user
query {
  user(id: "1") {
    name
    email
  }
}
```

### Order Service

```graphql
# Get all orders
query {
  orders {
    id
    status
    totalAmount
    items {
      sku
      warehouseId
      quantity
      unitPrice
    }
  }
}

# Get specific order
query {
  order(id: "ORD-001") {
    id
    status
    totalAmount
    items {
      sku
      quantity
    }
  }
}
```

---

## Project Structure

### Service Component Architecture

```mermaid
flowchart TB
    subgraph CatalogService["Catalog Service"]
        direction TB
        CS_Schema[("schema/
        catalog.graphqls")]
        
        subgraph CS_Fetchers["Fetchers Layer"]
            CS_QF[ProductQueryFetcher]
            CS_EF[ProductEntityFetcher]
        end
        
        subgraph CS_DataLoaders["DataLoader Layer"]
            CS_PL[ProductDataLoader]
            CS_CL[CategoryDataLoader]
        end
        
        subgraph CS_Service["Service Layer"]
            CS_PS[ProductService]
        end
        
        subgraph CS_Domain["Domain Layer"]
            CS_P[Product]
            CS_C[Category]
            CS_W[Warehouse]
        end
        
        CS_Schema --> CS_Fetchers
        CS_Fetchers --> CS_DataLoaders
        CS_DataLoaders --> CS_Service
        CS_Fetchers --> CS_Service
        CS_Service --> CS_Domain
    end
```

```mermaid
flowchart TB
    subgraph GatewayService["Gateway Service"]
        direction TB
        GW_Schema[("schema/
        gateway.graphqls")]
        
        subgraph GW_Fetchers["Fetchers Layer"]
            GW_CF[CatalogFetcher]
            GW_UF[UserFetcher]
            GW_OF[OrderFetcher]
            GW_AF[AggregationFetcher]
        end
        
        subgraph GW_Client["Client Layer"]
            GW_GC[GraphQLClient]
        end
        
        subgraph GW_Config["Config Layer"]
            GW_SC[SubgraphConfig]
            GW_WC[WebClientConfig]
        end
        
        GW_Schema --> GW_Fetchers
        GW_Fetchers --> GW_Client
        GW_Client --> GW_Config
    end
    
    GW_Client -->|HTTP| ExtCatalog[Catalog :8081]
    GW_Client -->|HTTP| ExtUser[User :8082]
    GW_Client -->|HTTP| ExtOrder[Order :8083]
```

### File Structure

```
graphql/
├── pom.xml                          # Parent POM with shared dependencies
│
├── catalog-service/
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/mohsiqba/catalog/
│       │   ├── CatalogApplication.java
│       │   ├── domain/
│       │   │   ├── Product.java         # Composite key entity
│       │   │   ├── ProductKey.java      # Key record for DataLoader
│       │   │   ├── Category.java
│       │   │   └── Warehouse.java       # Multiple @key example
│       │   ├── service/
│       │   │   └── ProductService.java
│       │   ├── dataloader/
│       │   │   ├── ProductDataLoader.java
│       │   │   └── CategoryDataLoader.java   # N+1 solution
│       │   └── fetcher/
│       │       ├── ProductQueryFetcher.java  # @DgsQuery examples
│       │       └── ProductEntityFetcher.java # @DgsEntityFetcher
│       └── resources/
│           ├── application.yml
│           └── schema/catalog.graphqls
│
├── order-service/
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/mohsiqba/order/
│       │   ├── OrderApplication.java
│       │   ├── domain/
│       │   │   ├── Order.java
│       │   │   ├── OrderItem.java
│       │   │   └── OrderStatus.java
│       │   ├── service/
│       │   │   └── OrderService.java
│       │   └── fetcher/
│       │       ├── OrderFetcher.java             # Cross-service refs
│       │       ├── ProductExtensionFetcher.java  # @requires example
│       │       └── CategoryExtensionFetcher.java
│       └── resources/
│           ├── application.yml
│           └── schema/order.graphqls    # @extends, @external
│
├── user-service/
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/mohsiqba/user/
│       │   ├── UserApplication.java
│       │   ├── domain/
│       │   │   ├── User.java
│       │   │   └── Address.java
│       │   ├── service/
│       │   │   └── UserService.java
│       │   └── fetcher/
│       │       └── UserFetcher.java
│       └── resources/
│           ├── application.yml
│           └── schema/user.graphqls
│
└── gateway/
    ├── pom.xml
    └── src/main/
        ├── java/com/mohsiqba/gateway/
        │   ├── GatewayApplication.java
        │   ├── config/
        │   │   ├── SubgraphConfig.java     # Service URLs configuration
        │   │   └── WebClientConfig.java    # HTTP client setup
        │   ├── client/
        │   │   └── GraphQLClient.java      # GraphQL HTTP client
        │   └── fetcher/
        │       ├── CatalogFetcher.java     # Delegates to catalog-service
        │       ├── UserFetcher.java        # Delegates to user-service
        │       ├── OrderFetcher.java       # Delegates to order-service
        │       └── AggregationFetcher.java # Combines data from all services
        └── resources/
            ├── application.yml             # Subgraph URLs configuration
            └── schema/gateway.graphqls     # Unified schema
```

---

## Key Learning Points

### Concept Map

```mermaid
mindmap
  root((GraphQL
    Federation))
    Schema
      Types
      Queries
      Mutations
      Enums
    DGS Framework
      @DgsComponent
      @DgsQuery
      @DgsData
      @DgsEntityFetcher
      @DgsDataLoader
    Federation
      @key
      @extends
      @external
      @requires
      @provides
      @shareable
    Gateway
      Query Delegation
      Data Aggregation
      BFF Pattern
    Performance
      DataLoaders
      Batch Loading
      N+1 Solution
```

### ✅ What You'll Learn

1. **GraphQL Basics**
   - Schema definition (types, queries, enums)
   - Field resolvers
   - Arguments and input types

2. **DGS Framework**
   - `@DgsComponent`, `@DgsQuery`, `@DgsData`
   - `@DgsEntityFetcher` for federation
   - `@DgsDataLoader` for batching

3. **DataLoaders**
   - Solving the N+1 problem
   - `BatchLoader` vs `MappedBatchLoader`
   - Composite keys in DataLoaders

4. **GraphQL Federation**
   - Entity ownership across services
   - `@key`, `@extends`, `@external`
   - `@requires` for computed fields
   - Entity references and representations

5. **Gateway Pattern**
   - Single entry point for clients
   - Query delegation to subgraphs
   - Data aggregation from multiple services
   - BFF (Backend-For-Frontend) pattern
   - WebClient for service-to-service communication

6. **Best Practices**
   - Separation of concerns (domain, service, fetcher)
   - Record classes for GraphQL types
   - Batch loading for performance
   - Configuration externalization

---

## Next Steps

To run the complete federation setup:

1. **Apollo Gateway** - Use Docker Compose to start all services with the gateway
2. **Automatic composition** - Gateway uses IntrospectAndCompose to build the supergraph

```bash
# Start all services with Apollo Gateway
docker-compose up --build

# Access the federated API at http://localhost:4000
```

---

## Additional Documentation

- **[Federation Annotations Guide](./docs/FEDERATION_ANNOTATIONS.md)** - Complete guide to all federation directives (`@key`, `@extends`, `@external`, `@requires`, `@provides`, `@shareable`, `@override`, `@inaccessible`)

## Resources

- [Netflix DGS Documentation](https://netflix.github.io/dgs/)
- [GraphQL Federation Specification](https://www.apollographql.com/docs/federation/)
- [Apollo Gateway](https://www.apollographql.com/docs/apollo-server/using-federation/apollo-gateway-setup/)
- [GraphQL Specification](https://spec.graphql.org/)

---

## License

This is a learning repository. Feel free to use and modify for educational purposes.

