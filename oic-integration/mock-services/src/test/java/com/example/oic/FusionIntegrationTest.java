package com.example.oic;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class FusionIntegrationTest {

    private static final String FSCM = "/fusion/fscmRestApi/resources/11.13.18.05";
    private static final String CRM = "/fusion/crmRestApi/resources/11.13.18.05";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void fusionOrderCreatesAccount() throws Exception {
        String createJson = """
                {
                  "BuyingPartyName": "Fusion Test Corp",
                  "BuyingPartyEmail": "fusion@test.com",
                  "TransactionalCurrencyCode": "USD",
                  "RequestedFulfillmentOrganizationName": "Seattle Mfg",
                  "orderedAmount": 15000
                }
                """;

        MvcResult created = mockMvc.perform(post(FSCM + "/salesOrdersForOrderHub")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.OrderNumber").exists())
                .andExpect(jsonPath("$.HeaderId").exists())
                .andReturn();

        String body = created.getResponse().getContentAsString();
        long headerId = com.fasterxml.jackson.databind.json.JsonMapper.builder()
                .build()
                .readTree(body)
                .get("HeaderId")
                .asLong();

        mockMvc.perform(post(CRM + "/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "OrganizationName": "Fusion Test Corp",
                                  "EmailAddress": "fusion@test.com",
                                  "SourceSystemReference": "SO-TEST",
                                  "CustomerClassCode": "ENTERPRISE"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.PartyNumber").exists());

        mockMvc.perform(patch(FSCM + "/salesOrdersForOrderHub/" + headerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"StatusCode\":\"OIC_SYNCED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.StatusCode").value("OIC_SYNCED"));

        mockMvc.perform(get(CRM + "/accounts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].EmailAddress").value("fusion@test.com"));
    }
}
