package com.example.oic.fusion.model;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

@JsonNaming(PropertyNamingStrategies.UpperCamelCaseStrategy.class)
public record FusionAccount(
        String partyNumber,
        String organizationName,
        String emailAddress,
        String sourceSystemReference,
        String customerClassCode
) {}
