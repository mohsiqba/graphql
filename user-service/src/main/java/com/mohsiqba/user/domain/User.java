package com.mohsiqba.user.domain;

public record User(
    String id,
    String email,
    String name,
    String phone,
    Address address,
    String createdAt,
    boolean isActive,
    boolean isPremium,
    // @inaccessible fields - internal use only
    Integer internalCreditScore,
    String internalLoyaltyTier
) {}
