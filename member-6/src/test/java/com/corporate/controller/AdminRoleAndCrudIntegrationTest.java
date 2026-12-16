package com.corporate.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.corporate.model.InquiryStatus;
import com.corporate.service.PortalDtos.BrandRequest;
import com.corporate.service.PortalDtos.InquiryRequest;
import com.corporate.service.PortalDtos.InquiryStatusRequest;
import com.corporate.service.PortalDtos.LoginRequest;
import com.corporate.service.PortalDtos.LoginResponse;
import com.corporate.service.PortalDtos.ProductRequest;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

/** Demonstrates: Integration test for Phase 3 public validation, CRUD endpoints, and ADMIN/EDITOR role enforcement. */
@SpringBootTest(properties = "corporate.socket.port=0")
@AutoConfigureMockMvc
class AdminRoleAndCrudIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void publicSiteAndAdminRoleRestrictionsWorkEndToEnd() throws Exception {
        // /admin route forwards to static admin.html
        this.mockMvc.perform(get("/admin"))
                .andExpect(status().isOk())
                .andExpect(forwardedUrl("/admin.html"));

        // Invalid inquiry triggers validation fieldErrors
        InquiryRequest invalidInquiry = new InquiryRequest("A", "bad-email", "", "Hi", "No");
        this.mockMvc.perform(post("/api/inquiries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(this.objectMapper.writeValueAsString(invalidInquiry)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.fieldErrors.senderEmail").exists());

        // Valid inquiry succeeds
        InquiryRequest validInquiry = new InquiryRequest(
                "Tariq Test", "tariq@example.com", "Partner Enterprise",
                "Catalog Request", "Please share current wholesale catalog pricing.");
        MvcResult inquiryRes = this.mockMvc.perform(post("/api/inquiries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(this.objectMapper.writeValueAsString(validInquiry)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("NEW"))
                .andReturn();
        long inquiryId = this.objectMapper.readTree(inquiryRes.getResponse().getContentAsString()).get("id").asLong();

        // Login as EDITOR and ADMIN
        String editorToken = login("editor@aegisgroup.com", "Editor@123");
        String adminToken = login("admin@aegisgroup.com", "Admin@123");

        // EDITOR cannot access user management
        this.mockMvc.perform(get("/api/admin/users")
                        .header("Authorization", "Bearer " + editorToken))
                .andExpect(status().isForbidden());

        // EDITOR can update inquiry status
        this.mockMvc.perform(patch("/api/admin/inquiries/" + inquiryId + "/status")
                        .header("Authorization", "Bearer " + editorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(this.objectMapper.writeValueAsString(
                                new InquiryStatusRequest(InquiryStatus.IN_REVIEW))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_REVIEW"));

        // EDITOR can create & update Brand and Product, but cannot delete
        MvcResult brandRes = this.mockMvc.perform(post("/api/admin/brands")
                        .header("Authorization", "Bearer " + editorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(this.objectMapper.writeValueAsString(
                                new BrandRequest("Temp Brand", "Test tagline", "Bangladesh", 1L))))
                .andExpect(status().isCreated())
                .andReturn();
        long brandId = this.objectMapper.readTree(brandRes.getResponse().getContentAsString()).get("id").asLong();

        MvcResult prodRes = this.mockMvc.perform(post("/api/admin/products")
                        .header("Authorization", "Bearer " + editorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(this.objectMapper.writeValueAsString(new ProductRequest(
                                "TST-901", "Temp Product", new BigDecimal("120.00"), 15,
                                "1 Pack", "Temporary test item description.", brandId, true))))
                .andExpect(status().isCreated())
                .andReturn();
        long prodId = this.objectMapper.readTree(prodRes.getResponse().getContentAsString()).get("id").asLong();

        this.mockMvc.perform(put("/api/admin/products/" + prodId)
                        .header("Authorization", "Bearer " + editorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(this.objectMapper.writeValueAsString(new ProductRequest(
                                "TST-901", "Temp Product Updated", new BigDecimal("135.00"), 20,
                                "1 Pack", "Updated test item description.", brandId, true))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Temp Product Updated"));

        // EDITOR deletion must fail with 403 Forbidden
        this.mockMvc.perform(delete("/api/admin/products/" + prodId)
                        .header("Authorization", "Bearer " + editorToken))
                .andExpect(status().isForbidden());
        this.mockMvc.perform(delete("/api/admin/brands/" + brandId)
                        .header("Authorization", "Bearer " + editorToken))
                .andExpect(status().isForbidden());

        // ADMIN can list users and delete test product & brand
        MvcResult usersRes = this.mockMvc.perform(get("/api/admin/users")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode usersArr = this.objectMapper.readTree(usersRes.getResponse().getContentAsString());
        assertThat(usersArr.size()).isGreaterThanOrEqualTo(2);

        this.mockMvc.perform(delete("/api/admin/products/" + prodId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());
        this.mockMvc.perform(delete("/api/admin/brands/" + brandId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());
    }

    private String login(String email, String password) throws Exception {
        MvcResult res = this.mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(this.objectMapper.writeValueAsString(new LoginRequest(email, password))))
                .andExpect(status().isOk())
                .andReturn();
        return this.objectMapper.readValue(res.getResponse().getContentAsString(), LoginResponse.class).token();
    }
}
