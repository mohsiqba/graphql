package com.mohsiqba.user.fetcher;

import com.mohsiqba.user.domain.User;
import com.mohsiqba.user.service.UserService;
import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsEntityFetcher;
import com.netflix.graphql.dgs.DgsQuery;
import com.netflix.graphql.dgs.InputArgument;

import java.util.List;
import java.util.Map;

@DgsComponent
public class UserFetcher {

    private final UserService userService;

    public UserFetcher(UserService userService) {
        this.userService = userService;
    }

    @DgsQuery
    public List<User> users() {
        return userService.findAll();
    }

    @DgsQuery
    public User user(@InputArgument String id) {
        return userService.findById(id);
    }

    @DgsQuery
    public User userByEmail(@InputArgument String email) {
        return userService.findByEmail(email);
    }

    /**
     * Entity fetcher for User
     * Used when other services reference User entities
     */
    @DgsEntityFetcher(name = "User")
    public User resolveUser(Map<String, Object> values) {
        System.out.println("👤 Entity fetch for User: " + values);
        return userService.findById((String) values.get("id"));
    }
}
