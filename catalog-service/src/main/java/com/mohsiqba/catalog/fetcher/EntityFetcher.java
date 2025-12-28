package com.mohsiqba.catalog.fetcher;

import com.mohsiqba.catalog.domain.Category;
import com.mohsiqba.catalog.domain.Product;
import com.mohsiqba.catalog.domain.Warehouse;
import com.mohsiqba.catalog.service.ProductService;
import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsEntityFetcher;

import java.util.Map;

/**
 * ============================================================================
 * CONCEPT: @DgsEntityFetcher - Federation Entity Resolution
 * ============================================================================
 * 
 * When another service references an entity owned by this service,
 * the Federation Gateway calls the _entities query.
 * 
 * @DgsEntityFetcher handles this by:
 * 1. Receiving the @key fields as a Map
 * 2. Looking up and returning the full entity
 * ============================================================================
 */
@DgsComponent
public class EntityFetcher {

    private final ProductService productService;

    public EntityFetcher(ProductService productService) {
        this.productService = productService;
    }

    /**
     * CONCEPT: Entity Fetcher with MULTIPLE @key definitions
     * 
     * Product has two @key directives:
     *   @key(fields: "id")
     *   @key(fields: "sku warehouseId")
     * 
     * We check which key fields are present and use appropriate lookup.
     */
    @DgsEntityFetcher(name = "Product")
    public Product resolveProduct(Map<String, Object> values) {
        System.out.println("🔍 Entity fetch for Product: " + values);
        
        // Check for simple 'id' key first
        if (values.containsKey("id")) {
            String id = (String) values.get("id");
            return productService.findProductById(id);
        }
        
        // Check for composite 'sku + warehouseId' key
        if (values.containsKey("sku") && values.containsKey("warehouseId")) {
            String sku = (String) values.get("sku");
            String warehouseId = (String) values.get("warehouseId");
            return productService.findProductBySku(sku, warehouseId);
        }
        
        throw new IllegalArgumentException(
            "Product requires either 'id' or 'sku + warehouseId' key fields"
        );
    }

    /**
     * Simple single-key entity fetcher for Category
     */
    @DgsEntityFetcher(name = "Category")
    public Category resolveCategory(Map<String, Object> values) {
        System.out.println("🔍 Entity fetch for Category: " + values);
        String id = (String) values.get("id");
        return productService.findCategoryById(id);
    }

    /**
     * CONCEPT: Entity with MULTIPLE @key - Alternative Lookups
     * 
     * Warehouse has two @key definitions:
     *   @key(fields: "id")
     *   @key(fields: "code")
     * 
     * Gateway can use EITHER key to look up a Warehouse.
     */
    @DgsEntityFetcher(name = "Warehouse")
    public Warehouse resolveWarehouse(Map<String, Object> values) {
        System.out.println("🔍 Entity fetch for Warehouse: " + values);
        
        if (values.containsKey("id")) {
            return productService.findWarehouseById((String) values.get("id"));
        }
        
        if (values.containsKey("code")) {
            return productService.findWarehouseByCode((String) values.get("code"));
        }
        
        throw new IllegalArgumentException("Warehouse requires either 'id' or 'code' key");
    }
}

