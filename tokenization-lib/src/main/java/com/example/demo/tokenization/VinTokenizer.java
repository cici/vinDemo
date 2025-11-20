package com.example.demo.tokenization;

/**
 * Interface for VIN (Vehicle Identification Number) tokenization.
 * Implementations should provide deterministic tokenization of VINs
 * for privacy-preserving storage and search.
 */
@FunctionalInterface
public interface VinTokenizer {

    /**
     * Tokenizes a plaintext VIN into a hex-encoded token.
     *
     * @param plainTextVin the plaintext VIN to tokenize (17 characters)
     * @return a hex-encoded token string
     * @throws IllegalArgumentException if the VIN is null or invalid
     */
    String tokenize(String plainTextVin);
}
