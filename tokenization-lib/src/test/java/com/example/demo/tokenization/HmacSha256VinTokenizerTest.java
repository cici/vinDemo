package com.example.demo.tokenization;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for HmacSha256VinTokenizer.
 */
class HmacSha256VinTokenizerTest {

    private static final String TEST_SECRET_KEY = "test-secret-key-12345";
    private HmacSha256VinTokenizer tokenizer;

    @BeforeEach
    void setUp() {
        tokenizer = new HmacSha256VinTokenizer(TEST_SECRET_KEY);
    }

    @Test
    void testDeterministicOutput() {
        // Given
        String testVin = "1HGBH41JXMN109186";

        // When - tokenize the same VIN 10 times
        String firstToken = tokenizer.tokenize(testVin);

        // Then - all tokens should be identical
        for (int i = 0; i < 10; i++) {
            String token = tokenizer.tokenize(testVin);
            assertThat(token)
                .as("Token should be deterministic on invocation %d", i)
                .isEqualTo(firstToken);
        }

        // Verify token is 64 characters (32 bytes as hex)
        assertThat(firstToken)
            .hasSize(64)
            .matches("^[0-9a-f]{64}$");
    }

    @Test
    void testDifferentVinsProduceDifferentTokens() {
        // Given - 5 different VINs
        String[] testVins = {
            "1HGBH41JXMN109186",
            "2HGFG12647H543221",
            "3FADP4EJ3FM123456",
            "5YJSA1E14HF123456",
            "WBADT43452G123456"
        };

        // When - tokenize all VINs
        Set<String> tokens = new HashSet<>();
        for (String vin : testVins) {
            tokens.add(tokenizer.tokenize(vin));
        }

        // Then - all tokens should be unique
        assertThat(tokens)
            .as("All VINs should produce unique tokens")
            .hasSize(testVins.length);
    }

    @Test
    void testKnownHmacSha256Vector() {
        // Given - known test vector
        // Using a simple test case: key="key", data="The quick brown fox jumps over the lazy dog"
        // Expected HMAC-SHA256: f7bc83f430538424b13298e6aa6fb143ef4d59a14946175997479dbc2d1a3cd8
        HmacSha256VinTokenizer testVectorTokenizer = new HmacSha256VinTokenizer("key");
        String testData = "The quick brown fox jumps over the lazy dog";
        String expectedToken = "f7bc83f430538424b13298e6aa6fb143ef4d59a14946175997479dbc2d1a3cd8";

        // When
        String actualToken = testVectorTokenizer.tokenize(testData);

        // Then
        assertThat(actualToken)
            .as("Known HMAC-SHA256 test vector should match")
            .isEqualTo(expectedToken);
    }

    @Test
    void testNullInput() {
        // When/Then
        assertThatThrownBy(() -> tokenizer.tokenize(null))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("VIN cannot be null");
    }

    @Test
    void testEmptyStringInput() {
        // When/Then
        assertThatThrownBy(() -> tokenizer.tokenize(""))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("VIN cannot be null or empty");
    }

    @Test
    void testConstructorWithNullKey() {
        // When/Then
        assertThatThrownBy(() -> new HmacSha256VinTokenizer(null))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Secret key cannot be null");
    }

    @Test
    void testConstructorWithEmptyKey() {
        // When/Then
        assertThatThrownBy(() -> new HmacSha256VinTokenizer(""))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Secret key cannot be null or empty");
    }

    @Test
    void testValidVinFormat() {
        // Given - a valid 17-character VIN
        String validVin = "1HGBH41JXMN109186";

        // When
        String token = tokenizer.tokenize(validVin);

        // Then
        assertThat(token)
            .isNotNull()
            .hasSize(64)
            .matches("^[0-9a-f]{64}$");
    }
}
