package com.mohsiqba.catalog.fetcher;

import com.mohsiqba.catalog.domain.Category;
import com.mohsiqba.catalog.domain.Product;
import com.mohsiqba.catalog.service.ProductService;
import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsData;
import com.netflix.graphql.dgs.DgsDataFetchingEnvironment;
import com.netflix.graphql.dgs.DgsQuery;
import com.netflix.graphql.dgs.InputArgument;
import org.dataloader.DataLoader;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@DgsComponent
public class ProductQueryFetcher {

    private final ProductService productService;

    public ProductQueryFetcher(ProductService productService) {
        this.productService = productService;
    }

    @DgsQuery
    public List<Product> products() {
        return productService.findAllProducts();
    }

    @DgsQuery
    public Product product(@InputArgument String id) {
        return productService.findProductById(id);
    }

    @DgsQuery
    public Product productBySku(@InputArgument String sku, @InputArgument String warehouseId) {
        return productService.findProductBySku(sku, warehouseId);
    }

    @DgsQuery
    public List<Category> categories() {
        return productService.findAllCategories();
    }

    @DgsQuery
    public Category category(@InputArgument String id) {
        return productService.findCategoryById(id);
    }

    /**
     * Resolves Product.category using DataLoader for batch loading
     */
    @DgsData(parentType = "Product", field = "category")
    public CompletableFuture<Category> productCategory(DgsDataFetchingEnvironment dfe) {
        DataLoader<String, Category> dataLoader = dfe.getDataLoader("categories");
        Product product = dfe.getSource();
        return dataLoader.load(product.categoryId());
    }

    /**
     * Resolves Category.products
     */
    @DgsData(parentType = "Category", field = "products")
    public List<Product> categoryProducts(DgsDataFetchingEnvironment dfe) {
        Category category = dfe.getSource();
        return productService.findProductsByCategory(category.id());
    }
}
