package com.example.oic;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class IntegrationFlowTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void orderEventSyncsToCrm() throws Exception {
        String orderJson = """
                {
                  "customerName": "Jane Doe",
                  "customerEmail": "jane@example.com",
                  "amount": 1500,
                  "currency": "USD"
                }
                """;

        mockMvc.perform(post("/erp/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(orderJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.orderId").exists());

        String eventJson = """
                {
                  "eventType": "ORDER_CREATED",
                  "eventId": "evt-001",
                  "timestamp": "2026-05-31T10:00:00Z",
                  "payload": {
                    "orderId": "ORD-TEST01",
                    "customerName": "Jane Doe",
                    "customerEmail": "jane@example.com",
                    "amount": 1500,
                    "currency": "USD",
                    "status": "NEW"
                  }
                }
                """;

        mockMvc.perform(post("/local-oic/ORDER_TO_CRM/1.0/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(eventJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.customerId").exists())
                .andExpect(jsonPath("$.status").value("SYNCED"));

        mockMvc.perform(get("/crm/customers/by-email").param("email", "jane@example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.segment").value("ENTERPRISE"));
    }
}
