package com.findit.api;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class FinditApiApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void contextLoadsAndHealthEndpointWorks() throws Exception {
        mockMvc.perform(get("/api/health")
                        .header("Origin", "https://findit-lost-found-six.vercel.app"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "https://findit-lost-found-six.vercel.app"))
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void fullWorkflowWorksWithPostgreSqlCompatibleQueriesAndCors() throws Exception {
        // 1. Register Finder & Claimant
        MvcResult finderRes = mockMvc.perform(post("/api/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Alice Finder",
                                  "email": "alice.pg@test.edu",
                                  "password": "secret123",
                                  "phone": "9876543210"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("alice.pg@test.edu"))
                .andReturn();
        int finderId = JsonPath.read(finderRes.getResponse().getContentAsString(), "$.id");

        MvcResult ownerRes = mockMvc.perform(post("/api/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Bob Owner",
                                  "email": "bob.pg@test.edu",
                                  "password": "secret123",
                                  "phone": "9876543211"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        int ownerId = JsonPath.read(ownerRes.getResponse().getContentAsString(), "$.id");

        // 2. Login
        mockMvc.perform(post("/api/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "bob.pg@test.edu",
                                  "password": "secret123"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Bob Owner"));

        // 3. Report Lost Item
        String today = LocalDate.now().toString();
        mockMvc.perform(post("/api/items/lost")
                        .param("userId", String.valueOf(ownerId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Blue Wallet",
                                  "description": "Leather wallet with metro card",
                                  "location": "Library",
                                  "category": "WALLET",
                                  "date": "%s"
                                }
                                """.formatted(today)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("LOST"));

        // 4. Search Lost Items with NULL & non-null filters (verifies PostgreSQL-safe Specifications)
        mockMvc.perform(get("/api/items/lost")
                        .header("Origin", "https://findit-lost-found-six.vercel.app"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "https://findit-lost-found-six.vercel.app"))
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));

        mockMvc.perform(get("/api/items/lost")
                        .param("keyword", "wallet")
                        .param("category", "WALLET"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Blue Wallet"));

        // 5. Report Found Item (triggers smart match notification to owner)
        MvcResult foundRes = mockMvc.perform(post("/api/items/found")
                        .param("userId", String.valueOf(finderId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Blue Wallet",
                                  "description": "Found near reading room",
                                  "location": "Library 1st Floor",
                                  "category": "WALLET",
                                  "date": "%s"
                                }
                                """.formatted(today)))
                .andExpect(status().isCreated())
                .andReturn();
        int foundId = JsonPath.read(foundRes.getResponse().getContentAsString(), "$.id");

        // 6. Retrieve Found Items
        mockMvc.perform(get("/api/items/found"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));

        // 7. Submit Claim + Reject + Re-submit + Approve
        MvcResult claim1Res = mockMvc.perform(post("/api/claims")
                        .param("claimantId", String.valueOf(ownerId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "foundItemId": %d,
                                  "proofDetails": "Initial wrong guess"
                                }
                                """.formatted(foundId)))
                .andExpect(status().isCreated())
                .andReturn();
        int claim1Id = JsonPath.read(claim1Res.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(put("/api/claims/{id}/reject", claim1Id)
                        .param("reviewerId", String.valueOf(finderId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REJECTED"));

        MvcResult claim2Res = mockMvc.perform(post("/api/claims")
                        .param("claimantId", String.valueOf(ownerId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "foundItemId": %d,
                                  "proofDetails": "Contains student ID #4412"
                                }
                                """.formatted(foundId)))
                .andExpect(status().isCreated())
                .andReturn();
        int claim2Id = JsonPath.read(claim2Res.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(put("/api/claims/{id}/approve", claim2Id)
                        .param("reviewerId", String.valueOf(finderId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));

        // 8. Notifications & Unread Count
        mockMvc.perform(get("/api/notifications/user/{userId}", ownerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(2))));

        mockMvc.perform(get("/api/notifications/user/{userId}/unread-count", ownerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.unreadCount", greaterThanOrEqualTo(1)));

        mockMvc.perform(put("/api/notifications/user/{userId}/read-all", ownerId))
                .andExpect(status().isNoContent());

        // 9. Dashboard Stats
        mockMvc.perform(get("/api/dashboard/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resolvedFoundItems", greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$.totalUsers", greaterThanOrEqualTo(2)));
    }
}
