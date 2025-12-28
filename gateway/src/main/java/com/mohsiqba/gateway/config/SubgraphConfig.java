package com.mohsiqba.gateway.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

/**
 * ============================================================================
 * CONCEPT: Gateway Configuration
 * ============================================================================
 * 
 * The Gateway needs to know the URLs of all subgraph services.
 * This configuration reads from application.yml:
 * 
 * subgraph:
 *   services:
 *     catalog:
 *       url: http://localhost:8081/graphql
 *     user:
 *       url: http://localhost:8082/graphql
 *     order:
 *       url: http://localhost:8083/graphql
 * ============================================================================
 */
@Configuration
@ConfigurationProperties(prefix = "subgraph")
public class SubgraphConfig {

    private Map<String, ServiceConfig> services;

    public Map<String, ServiceConfig> getServices() {
        return services;
    }

    public void setServices(Map<String, ServiceConfig> services) {
        this.services = services;
    }

    public String getCatalogUrl() {
        return services.get("catalog").getUrl();
    }

    public String getUserUrl() {
        return services.get("user").getUrl();
    }

    public String getOrderUrl() {
        return services.get("order").getUrl();
    }

    public static class ServiceConfig {
        private String url;

        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }
    }
}

