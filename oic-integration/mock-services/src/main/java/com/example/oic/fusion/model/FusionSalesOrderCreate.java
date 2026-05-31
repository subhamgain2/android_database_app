package com.example.oic.fusion.model;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;

@JsonNaming(PropertyNamingStrategies.UpperCamelCaseStrategy.class)
public record FusionSalesOrderCreate(
        @NotBlank String buyingPartyName,
        @Email String buyingPartyEmail,
        @NotBlank String transactionalCurrencyCode,
        @NotBlank String requestedFulfillmentOrganizationName,
        String customerPoNumber,
        BigDecimal orderedAmount
) {}
