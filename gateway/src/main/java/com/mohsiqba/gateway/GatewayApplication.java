package com.mohsiqba.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * ============================================================================
 * GRAPHQL GATEWAY - Single Entry Point
 * ============================================================================
 * 
 * The Gateway serves as the single entry point for all GraphQL queries.
 * 
 * Benefits of a Gateway:
 * 
 * 1. UNIFIED API
 *    - Clients interact with ONE endpoint instead of multiple services
 *    - Simplifies client-side code
 * 
 * 2. AGGREGATION
 *    - Gateway can combine data from multiple services in one query
 *    - Reduces round trips between client and server
 * 
 * 3. ABSTRACTION
 *    - Internal service structure is hidden from clients
 *    - Services can be refactored without affecting clients
 * 
 * 4. SECURITY
 *    - Single point for authentication/authorization
 *    - Rate limiting, logging, monitoring
 * 
 * How to use:
 * 
 * 1. Start all subgraph services:
 *    - Catalog Service on :8081
 *    - User Service on :8082
 *    - Order Service on :8083
 * 
 * 2. Start the Gateway on :8080
 * 
 * 3. Access GraphiQL at http://localhost:8080/graphiql
 * 
 * 4. Run queries - the gateway will delegate to appropriate services
 * 
 * ============================================================================
 */
@SpringBootApplication
@EnableConfigurationProperties
public class GatewayApplication {
    public static void main(String[] args) {
        System.out.println("🚀 Starting GraphQL Gateway...");
        System.out.println("📡 Subgraph services should be running:");
        System.out.println("   - Catalog: http://localhost:8081/graphql");
        System.out.println("   - User:    http://localhost:8082/graphql");
        System.out.println("   - Order:   http://localhost:8083/graphql");
        System.out.println("🌐 Gateway will be available at: http://localhost:8080/graphiql");
        
        SpringApplication.run(GatewayApplication.class, args);
    }
}
