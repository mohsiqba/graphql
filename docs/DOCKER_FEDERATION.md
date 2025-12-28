# Docker Federation Setup

This document explains how to run the complete GraphQL Federation setup with Apollo Gateway using Docker Compose.

---

## ⚠️ Important: Docker Desktop Required

> **Apollo Gateway (port 4000) requires Docker Desktop to be installed and running.**
> 
> Without Docker, you can only access individual services at ports 8081, 8082, 8083.

### Check if Docker is Running

```bash
# Check Docker status
docker --version
docker ps

# If you see "Cannot connect to the Docker daemon", start Docker Desktop first
```

### Alternative: Run Without Docker

If you don't have Docker, you can still run the services locally:

```bash
# Build
mvn clean package -DskipTests

# Start services in separate terminals
java -jar catalog-service/target/catalog-service-1.0.0.jar --server.port=8081
java -jar user-service/target/user-service-1.0.0.jar --server.port=8082
java -jar order-service/target/order-service-1.0.0.jar --server.port=8083

# Access GraphiQL (No Apollo Gateway)
# http://localhost:8081/graphiql  (Catalog)
# http://localhost:8082/graphiql  (User)
# http://localhost:8083/graphiql  (Order)
```

---

## Architecture

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                         Apollo Gateway :4000                                 │
│               (Node.js Federation Gateway with IntrospectAndCompose)        │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                             │
│  ┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐             │
│  │ Catalog Service │  │  User Service   │  │  Order Service  │             │
│  │     :8081       │  │     :8082       │  │     :8083       │             │
│  ├─────────────────┤  ├─────────────────┤  ├─────────────────┤             │
│  │ Product         │  │ User            │  │ Order           │             │
│  │ Category        │  │ Address         │  │ OrderItem       │             │
│  │ Warehouse       │  │                 │  │                 │             │
│  └─────────────────┘  └─────────────────┘  └─────────────────┘             │
│                                                                             │
└─────────────────────────────────────────────────────────────────────────────┘
```

## Prerequisites

| Requirement | Version | Check Command |
|-------------|---------|---------------|
| **Docker Desktop** | Latest | `docker --version` |
| **Java** | 21+ | `java --version` |
| **Maven** | 3.x | `mvn --version` |

## Quick Start

### Step 1: Verify Docker is Running

```bash
# Check Docker is installed
docker --version
# Expected: Docker version 24.x.x or higher

# Check Docker daemon is running
docker ps
# Expected: List of containers (can be empty)

# If you see "Cannot connect to Docker daemon":
# → Open Docker Desktop application first!
```

### Step 2: Build Services

```bash
cd /path/to/graphql
mvn clean package -DskipTests
```

### Step 3: Start All Services with Docker Compose

```bash
docker-compose up --build
```

Wait for all services to be healthy (about 30-60 seconds). You'll see logs like:
```
catalog-service    | Started CatalogApplication in 3.5 seconds
user-service       | Started UserApplication in 3.2 seconds
order-service      | Started OrderApplication in 3.8 seconds
apollo-gateway     | ✅ Apollo Gateway ready at http://localhost:4000/
```

### Step 4: Validate Services Are Running

```bash
# Check all containers are running
docker-compose ps

# Expected output:
# NAME              STATUS
# apollo-gateway    Up (healthy)
# catalog-service   Up (healthy)
# user-service      Up (healthy)
# order-service     Up (healthy)
```

### Step 5: Test Health Endpoints

```bash
# Test individual services
curl http://localhost:8081/actuator/health
curl http://localhost:8082/actuator/health
curl http://localhost:8083/actuator/health
# Expected: {"status":"UP"}
```

### Step 6: Access Apollo Sandbox

Open http://localhost:4000 in your browser.

You should see the **Apollo Sandbox** interface where you can run GraphQL queries.

### Step 7: Test Federation is Working

Run this test query in Apollo Sandbox to verify cross-service federation:

```graphql
# This query fetches data from ALL 3 services
query TestFederation {
  products {
    id
    name
    price              # From catalog-service
    stock              # @override: from order-service
    shippingEstimate   # @requires: needs weight from catalog
    purchaseCount      # From order-service (extends Product)
    category {
      name
    }
  }
  users {
    id
    name               # From user-service
    totalOrders        # From order-service (extends User)
    totalSpent         # From order-service
  }
}
```

**Or test via cURL:**

```bash
# Test federated query via Apollo Gateway
curl -X POST http://localhost:4000/ \
  -H "Content-Type: application/json" \
  -d '{
    "query": "{ products { id name shippingEstimate purchaseCount } users { id name totalOrders } }"
  }'
```

**Expected:** JSON response with data from all services combined.

---

## ✅ Verified Working Features

All federation features have been tested and verified:

| Feature | Status | Example |
|---------|--------|---------|
| `@key` (single) | ✅ | Product.id, User.id |
| `@key` (composite) | ✅ | Product.sku + warehouseId |
| `@key` (multiple) | ✅ | Warehouse.id or Warehouse.code |
| `@external` | ✅ | Referencing fields from other services |
| `@extends` | ✅ | Product, User, Order extensions |
| `@requires` | ✅ | shippingEstimate uses weight |
| `@shareable` | ✅ | Product.price resolvable by both services |
| `@override` | ✅ | stock overridden by order-service |
| `@inaccessible` | ✅ | internalCostPrice hidden from clients |

---

## Troubleshooting Checklist

| Issue | Solution |
|-------|----------|
| `Cannot connect to Docker daemon` | Start Docker Desktop application |
| `Port 4000 not accessible` | Wait for gateway to start, check `docker-compose logs gateway` |
| `Connection refused` | Services still starting, wait 30-60 seconds |
| `Container unhealthy` | Check logs: `docker-compose logs <service-name>` |
| `Build failed` | Run `mvn clean package -DskipTests` first |

## Service Endpoints

| Service | Port | GraphQL | Health |
|---------|------|---------|--------|
| **Apollo Gateway** | 4000 | http://localhost:4000 | - |
| **Catalog Service** | 8081 | http://localhost:8081/graphql | http://localhost:8081/actuator/health |
| **User Service** | 8082 | http://localhost:8082/graphql | http://localhost:8082/actuator/health |
| **Order Service** | 8083 | http://localhost:8083/graphql | http://localhost:8083/actuator/health |

## Federated Queries

With Apollo Gateway, you can query across all services in a single request:

### Query Products with Order Data

```graphql
query ProductsWithOrderInfo {
  products {
    id
    name
    price                    # From catalog-service
    stock                    # @override: from order-service
    shippingEstimate         # @requires: needs weight from catalog
    purchaseCount            # From order-service
    category {
      name
    }
  }
}
```

### Query Users with Orders

```graphql
query UsersWithOrders {
  users {
    id
    name
    email
    totalOrders              # From order-service
    totalSpent               # From order-service
    address {
      city
      state
    }
  }
}
```

### Query Orders with Full Details

```graphql
query OrdersWithDetails {
  orders {
    id
    status
    totalAmount
    user {                   # Resolved from user-service
      name
      email
    }
    items {
      quantity
      unitPrice
      product {              # Resolved from catalog-service
        name
        price
        shippingEstimate     # Computed in order-service
      }
    }
  }
}
```

### Composite Key Lookup

```graphql
# Same SKU in different warehouses = different products
query CompositeKeyDemo {
  wh1: productBySku(sku: "SKU001", warehouseId: "WH1") {
    id name sku warehouseId stock
  }
  wh2: productBySku(sku: "SKU001", warehouseId: "WH2") {
    id name sku warehouseId stock
  }
}
```

## How Federation Works

### Request Flow

```
1. Client sends query to Apollo Gateway (:4000)
   ↓
2. Gateway parses query and creates query plan
   ↓
3. Gateway identifies which subgraphs own which fields
   ↓
4. Gateway executes parallel/sequential fetches:
   - catalog-service for products, categories
   - order-service for orders, order-specific product fields
   - user-service for users
   ↓
5. Gateway merges results and returns to client
```

### Entity Resolution Example

When you query `order.user`:

```
1. order-service returns Order with userId: "U1"
2. Gateway sees User @key(fields: "id")
3. Gateway calls user-service._entities with:
   { __typename: "User", id: "U1" }
4. user-service returns full User object
5. Gateway merges into final response
```

## Federation Features in Action

### @shareable

Both `catalog-service` and `order-service` can resolve `Product.price`:

```graphql
# Gateway may choose either service based on query plan
query {
  products {
    price  # Could come from either service
  }
}
```

### @override

`order-service` overrides `Product.stock` from `catalog-service`:

```graphql
query {
  products {
    stock  # Always comes from order-service (real-time)
  }
}
```

### @requires

`Product.shippingEstimate` requires `weight` from `catalog-service`:

```graphql
query {
  products {
    shippingEstimate  # Gateway fetches weight first, then calls order-service
  }
}
```

### @inaccessible

Internal fields are hidden from the public API:

```graphql
# This query will FAIL through Apollo Gateway:
query {
  products {
    internalCostPrice    # ❌ Not exposed
    internalSupplierId   # ❌ Not exposed
  }
}
```

## Docker Commands

```bash
# Start all services
docker-compose up -d

# View logs
docker-compose logs -f

# View specific service logs
docker-compose logs -f gateway
docker-compose logs -f catalog-service

# Stop all services
docker-compose down

# Rebuild and restart
docker-compose up --build -d

# Restart gateway (after schema changes)
docker-compose restart gateway
```

## Troubleshooting

### Services Not Starting

```bash
# Check logs
docker-compose logs catalog-service

# Verify health
curl http://localhost:8081/actuator/health
```

### Gateway Can't Connect to Services

```bash
# Ensure services are healthy first
docker-compose ps

# Check network
docker network ls
docker network inspect graphql_federation-network
```

### Query Errors

Check gateway logs for query plan errors:

```bash
docker-compose logs -f gateway
```

## Project Structure

```
graphql/
├── docker-compose.yml           # Orchestrates all services
├── apollo-gateway/              # Node.js Apollo Gateway
│   ├── package.json             # Gateway dependencies
│   ├── index.js                 # Gateway configuration
│   └── Dockerfile               # Gateway Docker image
├── catalog-service/
│   └── Dockerfile
├── user-service/
│   └── Dockerfile
└── order-service/
    └── Dockerfile
```
