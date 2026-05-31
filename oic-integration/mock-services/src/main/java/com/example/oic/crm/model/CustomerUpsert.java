package com.example.oic.crm.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CustomerUpsert(
        @NotBlank @Email String email,
        @NotBlank String fullName,
        String externalReference,
        String segment
) {}
