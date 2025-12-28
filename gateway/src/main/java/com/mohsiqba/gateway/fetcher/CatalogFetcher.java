package com.mohsiqba.gateway.fetcher;

import com.mohsiqba.gateway.client.GraphQLClient;
import com.mohsiqba.gateway.config.SubgraphConfig;
import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsQuery;
import com.netflix.graphql.dgs.InputArgument;

import java.util.List;
import java.util.Map;

/**
 * ============================================================================
 * CONCEPT: Gateway Fetcher - Delegating to Catalog Service
 * ============================================================================
 * 
 * This fetcher handles catalog-related queries by delegating them to the
 * Catalog subgraph service running on port 8081.
 * 
 * The Gateway acts as a PROXY:
 * 1. Client sends query to Gateway
 * 2. Gateway forwards query to Catalog Service
 * 3. Catalog Service returns data
 * 4. Gateway returns data to Client
 * 
 * ============================================================================
 */
@DgsComponent
public class CatalogFetcher {

    private final GraphQLClient graphQLClient;
    private final SubgraphConfig config;

    public CatalogFetcher(GraphQLClient graphQLClient, SubgraphConfig config) {
        this.graphQLClient = graphQLClient;
        this.config = config;
    }

    /**
     * Delegates 'products' query to Catalog Service
     */
    @DgsQuery
    public List<Map<String, Object>> products() {
        String query = """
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
            """;

        return graphQLClient.executeAndGetList(config.getCatalogUrl(), query, "products");
    }

    /**
     * Delegates 'product' query with arguments to Catalog Service
     */
    @DgsQuery
    public Map<String, Object> product(@InputArgument String sku, @InputArgument String warehouseId) {
        String query = """
            query($sku: String!, $warehouseId: String!) {
                product(sku: $sku, warehouseId: $warehouseId) {
                    sku
                    warehouseId
                    name
                    price
                    stock
                    weight
                    category {
                        id
                        name
                    }
                }
            }
            """;

        Map<String, Object> variables = Map.of("sku", sku, "warehouseId", warehouseId);
        return graphQLClient.executeAndGetObject(config.getCatalogUrl(), query, "product", variables);
    }

    /**
     * Delegates 'categories' query to Catalog Service
     */
    @DgsQuery
    public List<Map<String, Object>> categories() {
        String query = """
            query {
                categories {
                    id
                    name
                    description
                }
            }
            """;

        return graphQLClient.executeAndGetList(config.getCatalogUrl(), query, "categories");
    }
}

