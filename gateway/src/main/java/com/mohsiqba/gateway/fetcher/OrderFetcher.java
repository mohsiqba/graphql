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
 * CONCEPT: Gateway Fetcher - Delegating to Order Service
 * ============================================================================
 */
@DgsComponent
public class OrderFetcher {

    private final GraphQLClient graphQLClient;
    private final SubgraphConfig config;

    public OrderFetcher(GraphQLClient graphQLClient, SubgraphConfig config) {
        this.graphQLClient = graphQLClient;
        this.config = config;
    }

    @DgsQuery
    public List<Map<String, Object>> orders() {
        String query = """
            query {
                orders {
                    id
                    userId
                    totalAmount
                    status
                    items {
                        sku
                        warehouseId
                        quantity
                        unitPrice
                    }
                }
            }
            """;

        return graphQLClient.executeAndGetList(config.getOrderUrl(), query, "orders");
    }

    @DgsQuery
    public Map<String, Object> order(@InputArgument String id) {
        String query = """
            query($id: ID!) {
                order(id: $id) {
                    id
                    userId
                    totalAmount
                    status
                    items {
                        sku
                        warehouseId
                        quantity
                        unitPrice
                    }
                }
            }
            """;

        Map<String, Object> variables = Map.of("id", id);
        return graphQLClient.executeAndGetObject(config.getOrderUrl(), query, "order", variables);
    }
}

