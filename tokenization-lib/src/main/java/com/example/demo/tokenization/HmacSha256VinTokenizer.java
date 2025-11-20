package com.example.demo.tokenization;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * HMAC-SHA256 based implementation of VinTokenizer.
 * Provides deterministic, one-way tokenization of VINs using HMAC-SHA256.
 * This class is configured as a Spring bean via TokenizationConfig.
 */
public class HmacSha256VinTokenizer implements VinTokenizer {

    private static final String HMAC_SHA256_ALGORITHM = "HmacSHA256";
    private final String secretKey;

    /**
     * Constructs a new HmacSha256VinTokenizer with the specified secret key.
     *
     * @param secretKey the secret key for HMAC computation
     * @throws IllegalArgumentException if secretKey is null or empty
     */
    public HmacSha256VinTokenizer(String secretKey) {
        if (secretKey == null || secretKey.isEmpty()) {
            throw new IllegalArgumentException("Secret key cannot be null or empty");
        }
        this.secretKey = secretKey;
    }

    /**
     * Tokenizes a plaintext VIN using HMAC-SHA256.
     *
     * @param plainTextVin the plaintext VIN to tokenize
     * @return a lowercase hex-encoded token string (64 characters)
     * @throws IllegalArgumentException if plainTextVin is null or empty
     * @throws RuntimeException if HMAC computation fails
     */
    @Override
    public String tokenize(String plainTextVin) {
        if (plainTextVin == null || plainTextVin.isEmpty()) {
            throw new IllegalArgumentException("VIN cannot be null or empty");
        }

        try {
            // Create SecretKeySpec from the secret key
            SecretKeySpec secretKeySpec = new SecretKeySpec(
                secretKey.getBytes(StandardCharsets.UTF_8),
                HMAC_SHA256_ALGORITHM
            );

            // Get Mac instance and initialize with secret key
            Mac mac = Mac.getInstance(HMAC_SHA256_ALGORITHM);
            mac.init(secretKeySpec);

            // Compute HMAC of the plaintext VIN
            byte[] hmacBytes = mac.doFinal(plainTextVin.getBytes(StandardCharsets.UTF_8));

            // Convert to lowercase hex string using Java 17 HexFormat
            return HexFormat.of().formatHex(hmacBytes);

        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("HMAC-SHA256 algorithm not available", e);
        } catch (InvalidKeyException e) {
            throw new RuntimeException("Invalid secret key for HMAC", e);
        }
    }
}
