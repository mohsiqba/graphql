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
 * CONCEPT: Gateway Fetcher - Delegating to User Service
 * ============================================================================
 */
@DgsComponent
public class UserFetcher {

    private final GraphQLClient graphQLClient;
    private final SubgraphConfig config;

    public UserFetcher(GraphQLClient graphQLClient, SubgraphConfig config) {
        this.graphQLClient = graphQLClient;
        this.config = config;
    }

    @DgsQuery
    public List<Map<String, Object>> users() {
        String query = """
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
            """;

        return graphQLClient.executeAndGetList(config.getUserUrl(), query, "users");
    }

    @DgsQuery
    public Map<String, Object> user(@InputArgument String id) {
        String query = """
            query($id: ID!) {
                user(id: $id) {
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
            """;

        Map<String, Object> variables = Map.of("id", id);
        return graphQLClient.executeAndGetObject(config.getUserUrl(), query, "user", variables);
    }
}

