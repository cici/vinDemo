package com.example.demo.controller;

import com.example.demo.tokenization.VinTokenizer;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * REST API controller for VIN tokenization.
 * Provides endpoints for browser extensions to tokenize VINs.
 */
@RestController
@RequestMapping("/api/tokenize")
public class TokenizationController {

    private final VinTokenizer vinTokenizer;

    public TokenizationController(VinTokenizer vinTokenizer) {
        this.vinTokenizer = vinTokenizer;
    }

    /**
     * Tokenizes a single VIN provided in the request body.
     *
     * @param request request containing the VIN to tokenize
     * @return response containing the tokenized VIN
     */
    @PostMapping
    public ResponseEntity<TokenizeResponse> tokenizeVin(@RequestBody TokenizeRequest request) {
        try {
            if (request.getVin() == null || request.getVin().trim().isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(new TokenizeResponse(null, "VIN cannot be empty"));
            }

            String token = vinTokenizer.tokenize(request.getVin().trim());
            return ResponseEntity.ok(new TokenizeResponse(token, null));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                .body(new TokenizeResponse(null, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new TokenizeResponse(null, "Failed to tokenize VIN: " + e.getMessage()));
        }
    }

    /**
     * Tokenizes multiple VINs provided in the request body.
     *
     * @param request request containing multiple VINs to tokenize
     * @return response containing the tokenized VINs mapped to their original values
     */
    @PostMapping("/batch")
    public ResponseEntity<BatchTokenizeResponse> tokenizeVinBatch(@RequestBody BatchTokenizeRequest request) {
        try {
            if (request.getVins() == null || request.getVins().isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(new BatchTokenizeResponse(null, "VIN list cannot be empty"));
            }

            Map<String, String> tokens = new HashMap<>();
            for (String vin : request.getVins()) {
                if (vin != null && !vin.trim().isEmpty()) {
                    try {
                        String token = vinTokenizer.tokenize(vin.trim());
                        tokens.put(vin.trim(), token);
                    } catch (IllegalArgumentException e) {
                        // Skip invalid VINs but continue processing others
                        tokens.put(vin.trim(), "ERROR: " + e.getMessage());
                    }
                }
            }

            return ResponseEntity.ok(new BatchTokenizeResponse(tokens, null));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new BatchTokenizeResponse(null, "Failed to tokenize VINs: " + e.getMessage()));
        }
    }

    /**
     * Health check endpoint.
     *
     * @return simple health status
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "tokenization-api");
        return ResponseEntity.ok(response);
    }

    // Request/Response DTOs

    public static class TokenizeRequest {
        private String vin;

        public String getVin() {
            return vin;
        }

        public void setVin(String vin) {
            this.vin = vin;
        }
    }

    public static class TokenizeResponse {
        private String token;
        private String error;

        public TokenizeResponse(String token, String error) {
            this.token = token;
            this.error = error;
        }

        public String getToken() {
            return token;
        }

        public void setToken(String token) {
            this.token = token;
        }

        public String getError() {
            return error;
        }

        public void setError(String error) {
            this.error = error;
        }
    }

    public static class BatchTokenizeRequest {
        private java.util.List<String> vins;

        public java.util.List<String> getVins() {
            return vins;
        }

        public void setVins(java.util.List<String> vins) {
            this.vins = vins;
        }
    }

    public static class BatchTokenizeResponse {
        private Map<String, String> tokens;
        private String error;

        public BatchTokenizeResponse(Map<String, String> tokens, String error) {
            this.tokens = tokens;
            this.error = error;
        }

        public Map<String, String> getTokens() {
            return tokens;
        }

        public void setTokens(Map<String, String> tokens) {
            this.tokens = tokens;
        }

        public String getError() {
            return error;
        }

        public void setError(String error) {
            this.error = error;
        }
    }
}
