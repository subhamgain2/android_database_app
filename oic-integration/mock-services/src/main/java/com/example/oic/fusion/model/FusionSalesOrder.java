package com.example.oic.fusion.model;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import java.math.BigDecimal;
import java.time.Instant;

@JsonNaming(PropertyNamingStrategies.UpperCamelCaseStrategy.class)
public record FusionSalesOrder(
        long headerId,
        String orderNumber,
        String statusCode,
        String buyingPartyName,
        String buyingPartyEmail,
        String transactionalCurrencyCode,
        BigDecimal orderedAmount,
        String customerPoNumber,
        Instant creationDate
) {}
