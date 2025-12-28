package com.mohsiqba.user.domain;

public record Address(
    String street,
    String city,
    String state,
    String zipCode,
    String country
) {}
