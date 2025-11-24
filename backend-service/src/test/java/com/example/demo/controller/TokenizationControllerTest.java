package com.example.demo.controller;

import com.example.demo.BackendServiceApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for TokenizationController.
 */
@SpringBootTest(classes = BackendServiceApplication.class)
@AutoConfigureMockMvc
class TokenizationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void testHealthEndpoint() throws Exception {
        mockMvc.perform(get("/api/tokenize/health"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("UP"))
            .andExpect(jsonPath("$.service").value("tokenization-api"));
    }

    @Test
    void testTokenizeVin_Success() throws Exception {
        String requestBody = "{\"vin\":\"1HGBH41JXMN109186\"}";

        mockMvc.perform(post("/api/tokenize")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.token").exists())
            .andExpect(jsonPath("$.token").isNotEmpty())
            .andExpect(jsonPath("$.error").doesNotExist());
    }

    @Test
    void testTokenizeVin_EmptyVin() throws Exception {
        String requestBody = "{\"vin\":\"\"}";

        mockMvc.perform(post("/api/tokenize")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.token").doesNotExist())
            .andExpect(jsonPath("$.error").value("VIN cannot be empty"));
    }

    @Test
    void testTokenizeVin_NullVin() throws Exception {
        String requestBody = "{\"vin\":null}";

        mockMvc.perform(post("/api/tokenize")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void testTokenizeVinBatch_Success() throws Exception {
        String requestBody = "{\"vins\":[\"1HGBH41JXMN109186\",\"2HGBH41JXMN109187\"]}";

        mockMvc.perform(post("/api/tokenize/batch")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.tokens").exists())
            .andExpect(jsonPath("$.tokens['1HGBH41JXMN109186']").exists())
            .andExpect(jsonPath("$.tokens['2HGBH41JXMN109187']").exists())
            .andExpect(jsonPath("$.error").doesNotExist());
    }

    @Test
    void testTokenizeVinBatch_EmptyList() throws Exception {
        String requestBody = "{\"vins\":[]}";

        mockMvc.perform(post("/api/tokenize/batch")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error").value("VIN list cannot be empty"));
    }

    @Test
    void testTokenizeVinBatch_WithInvalidVin() throws Exception {
        String requestBody = "{\"vins\":[\"1HGBH41JXMN109186\",\"\"]}";

        mockMvc.perform(post("/api/tokenize/batch")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.tokens['1HGBH41JXMN109186']").exists())
            // Empty VIN should be skipped
            .andExpect(jsonPath("$.error").doesNotExist());
    }

    @Test
    void testTokenizeVin_Deterministic() throws Exception {
        String requestBody = "{\"vin\":\"1HGBH41JXMN109186\"}";

        // First call
        String result1 = mockMvc.perform(post("/api/tokenize")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsString();

        // Second call with same VIN
        String result2 = mockMvc.perform(post("/api/tokenize")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsString();

        // Results should be identical (deterministic tokenization)
        assert result1.equals(result2) : "Tokenization should be deterministic";
    }
}
