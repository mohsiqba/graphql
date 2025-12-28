package com.mohsiqba.catalog.dataloader;

import com.mohsiqba.catalog.domain.Product;
import com.mohsiqba.catalog.domain.ProductKey;
import com.mohsiqba.catalog.service.ProductService;
import com.netflix.graphql.dgs.DgsDataLoader;
import org.dataloader.MappedBatchLoader;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;

/**
 * ============================================================================
 * CONCEPT: DataLoader with COMPOSITE KEY
 * ============================================================================
 * 
 * When your entity has a composite key (sku + warehouseId), your DataLoader
 * key type should be a record/class containing both fields.
 * 
 * ProductKey is a record with: sku, warehouseId
 * ============================================================================
 */
@DgsDataLoader(name = "products")
public class ProductDataLoader implements MappedBatchLoader<ProductKey, Product> {

    private final ProductService productService;

    public ProductDataLoader(ProductService productService) {
        this.productService = productService;
    }

    /**
     * Batch loads products by their composite key (sku + warehouseId)
     */
    @Override
    public CompletionStage<Map<ProductKey, Product>> load(Set<ProductKey> keys) {
        return CompletableFuture.supplyAsync(() -> 
            productService.findByKeys(keys)
        );
    }
}
