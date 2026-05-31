package com.example.oic.fusion.model;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@JsonNaming(PropertyNamingStrategies.UpperCamelCaseStrategy.class)
public record FusionAccountUpsert(
        @NotBlank String organizationName,
        @NotBlank @Email String emailAddress,
        String sourceSystemReference,
        String customerClassCode
) {}
