package com.findit.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.findit.api.dto.ClaimCreateRequest;
import com.findit.api.dto.ItemCreateRequest;
import com.findit.api.dto.UserLoginRequest;
import com.findit.api.dto.UserRegisterRequest;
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

    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

    @Test
    void contextLoadsAndHealthEndpointWorks() throws Exception {
        mockMvc.perform(get("/api/health")
                        .header("Origin", "https://findit-lost-found.vercel.app"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "https://findit-lost-found.vercel.app"))
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void fullWorkflowWorksWithPostgreSqlCompatibleQueriesAndCors() throws Exception {
        // 1. Register Finder & Claimant
        MvcResult finderRes = mockMvc.perform(post("/api/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new UserRegisterRequest("Alice Finder", "alice.pg@test.edu", "secret123", "9876543210"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("alice.pg@test.edu"))
                .andReturn();
        int finderId = objectMapper.readTree(finderRes.getResponse().getContentAsString()).get("id").asInt();

        MvcResult ownerRes = mockMvc.perform(post("/api/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new UserRegisterRequest("Bob Owner", "bob.pg@test.edu", "secret123", "9876543211"))))
                .andExpect(status().isCreated())
                .andReturn();
        int ownerId = objectMapper.readTree(ownerRes.getResponse().getContentAsString()).get("id").asInt();

        // 2. Login
        mockMvc.perform(post("/api/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new UserLoginRequest("bob.pg@test.edu", "secret123"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Bob Owner"));

        // 3. Report Lost Item
        mockMvc.perform(post("/api/items/lost")
                        .param("userId", String.valueOf(ownerId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new ItemCreateRequest("Blue Wallet", "Leather wallet with metro card", "Library", "WALLET", LocalDate.now(), null))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("LOST"));

        // 4. Search Lost Items with NULL & non-null filters (verifies PostgreSQL-safe Specifications)
        mockMvc.perform(get("/api/items/lost")
                        .header("Origin", "https://findit-lost-found.vercel.app"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "https://findit-lost-found.vercel.app"))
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
                        .content(objectMapper.writeValueAsString(
                                new ItemCreateRequest("Blue Wallet", "Found near reading room", "Library 1st Floor", "WALLET", LocalDate.now(), null))))
                .andExpect(status().isCreated())
                .andReturn();
        int foundId = objectMapper.readTree(foundRes.getResponse().getContentAsString()).get("id").asInt();

        // 6. Retrieve Found Items
        mockMvc.perform(get("/api/items/found"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));

        // 7. Submit Claim + Reject + Re-submit + Approve
        MvcResult claim1Res = mockMvc.perform(post("/api/claims")
                        .param("claimantId", String.valueOf(ownerId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ClaimCreateRequest(foundId, "Initial wrong guess"))))
                .andExpect(status().isCreated())
                .andReturn();
        int claim1Id = objectMapper.readTree(claim1Res.getResponse().getContentAsString()).get("id").asInt();

        mockMvc.perform(put("/api/claims/{id}/reject", claim1Id)
                        .param("reviewerId", String.valueOf(finderId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REJECTED"));

        MvcResult claim2Res = mockMvc.perform(post("/api/claims")
                        .param("claimantId", String.valueOf(ownerId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ClaimCreateRequest(foundId, "Contains student ID #4412"))))
                .andExpect(status().isCreated())
                .andReturn();
        int claim2Id = objectMapper.readTree(claim2Res.getResponse().getContentAsString()).get("id").asInt();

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
        MvcResult statsRes = mockMvc.perform(get("/api/dashboard/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resolvedFoundItems", greaterThanOrEqualTo(1)))
                .andReturn();
        JsonNode stats = objectMapper.readTree(statsRes.getResponse().getContentAsString());
        if (stats.get("totalUsers").asInt() < 2) {
            throw new AssertionError("Expected at least 2 users in dashboard stats");
        }
    }
}
