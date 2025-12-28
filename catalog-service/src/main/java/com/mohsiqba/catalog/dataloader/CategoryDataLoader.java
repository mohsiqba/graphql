package com.mohsiqba.catalog.dataloader;

import com.mohsiqba.catalog.domain.Category;
import com.mohsiqba.catalog.service.ProductService;
import com.netflix.graphql.dgs.DgsDataLoader;
import org.dataloader.BatchLoader;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;

/**
 * ============================================================================
 * CONCEPT: DataLoader - Batch Loading to Solve N+1 Problem
 * ============================================================================
 * 
 * WITHOUT DataLoader:
 *   Query 10 products → 10 separate DB calls for categories
 * 
 * WITH DataLoader:
 *   Query 10 products → 1 batch DB call for all 10 categories
 * 
 * DataLoader:
 * 1. Collects all category IDs requested in a single execution
 * 2. Batches them into one call to findCategoriesByIds()
 * 3. Returns results in the same order as requested keys
 * ============================================================================
 */
@DgsDataLoader(name = "categories")
public class CategoryDataLoader implements BatchLoader<String, Category> {

    private final ProductService productService;

    public CategoryDataLoader(ProductService productService) {
        this.productService = productService;
    }

    @Override
    public CompletionStage<List<Category>> load(List<String> keys) {
        System.out.println("🔄 CategoryDataLoader batching " + keys.size() + " keys: " + keys);
        
        return CompletableFuture.supplyAsync(() -> {
            // Fetch all categories in one batch
            Map<String, Category> categoriesMap = productService.findCategoriesByIds(new HashSet<>(keys));
            
            // Return in the SAME ORDER as the input keys
            // This is critical for DataLoader to work correctly!
            List<Category> result = new ArrayList<>();
            for (String key : keys) {
                result.add(categoriesMap.get(key));
            }
            
            return result;
        });
    }
}
