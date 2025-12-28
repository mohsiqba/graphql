package com.mohsiqba.user.service;

import com.mohsiqba.user.domain.Address;
import com.mohsiqba.user.domain.User;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class UserService {

    private static final Map<String, User> USERS = new LinkedHashMap<>();
    private static final Map<String, User> USERS_BY_EMAIL = new HashMap<>();

    static {
        // Users with @inaccessible internal fields
        List<User> users = List.of(
            new User(
                "U1", "alice@example.com", "Alice Johnson", "+1-555-0101",
                new Address("123 Main St", "New York", "NY", "10001", "USA"),
                "2023-01-15T10:00:00Z", true, true,
                780, "GOLD"  // internalCreditScore, internalLoyaltyTier
            ),
            new User(
                "U2", "bob@example.com", "Bob Smith", "+1-555-0102",
                new Address("456 Oak Ave", "Los Angeles", "CA", "90001", "USA"),
                "2023-03-20T14:30:00Z", true, false,
                650, "SILVER"
            ),
            new User(
                "U3", "carol@example.com", "Carol Davis", "+1-555-0103",
                new Address("789 Pine Rd", "Chicago", "IL", "60601", "USA"),
                "2023-06-10T09:15:00Z", true, true,
                820, "PLATINUM"
            ),
            new User(
                "U4", "david@example.com", "David Wilson", null,
                new Address("321 Elm St", "Houston", "TX", "77001", "USA"),
                "2024-01-05T16:45:00Z", false, false,
                550, "BRONZE"
            )
        );

        for (User u : users) {
            USERS.put(u.id(), u);
            USERS_BY_EMAIL.put(u.email(), u);
        }
    }

    public List<User> findAll() {
        return USERS.values().stream()
            .filter(User::isActive)
            .toList();
    }

    public User findById(String id) {
        System.out.println("👤 Finding user by id: " + id);
        return USERS.get(id);
    }

    public User findByEmail(String email) {
        System.out.println("👤 Finding user by email: " + email);
        return USERS_BY_EMAIL.get(email);
    }

    public boolean isPremiumUser(String userId) {
        User user = USERS.get(userId);
        return user != null && user.isPremium();
    }

    public Address getShippingAddress(String userId) {
        User user = USERS.get(userId);
        return user != null ? user.address() : null;
    }
}
