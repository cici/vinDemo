package com.example.demo.config;

import com.example.demo.tokenization.HmacSha256VinTokenizer;
import com.example.demo.tokenization.VinTokenizer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration class for VIN tokenization.
 * Provides VinTokenizer bean with secret key from application properties.
 */
@Configuration
public class TokenizationConfig {

    private static final int MIN_KEY_LENGTH = 32;

    @Value("${tokenization.secret.key}")
    private String secretKey;

    /**
     * Creates a VinTokenizer bean configured with the secret key from application properties.
     *
     * @return configured VinTokenizer instance
     * @throws IllegalArgumentException if secret key is too short
     */
    @Bean
    public VinTokenizer vinTokenizer() {
        // Validate secret key length for security
        if (secretKey == null || secretKey.length() < MIN_KEY_LENGTH) {
            throw new IllegalArgumentException(
                String.format("Tokenization secret key must be at least %d characters long. " +
                    "Current length: %d. Please set a stronger key in application.properties " +
                    "or via environment variables.",
                    MIN_KEY_LENGTH,
                    secretKey != null ? secretKey.length() : 0)
            );
        }

        return new HmacSha256VinTokenizer(secretKey);
    }
}
