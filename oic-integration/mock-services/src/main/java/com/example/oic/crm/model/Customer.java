package com.example.oic.crm.model;

import java.time.Instant;

public record Customer(
        String customerId,
        String email,
        String fullName,
        String externalReference,
        String segment,
        Instant updatedAt
) {}
