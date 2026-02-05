# VIN Search Flow - Communication & Security Diagram

## Sequence Diagram: VIN Search with Tokenization

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                                    USER'S BROWSER                                   │
│                                                                                     │
│  ┌──────────────────┐              ┌─────────────────────────┐                    │
│  │  Temporal UI     │              │ Browser Extension       │                    │
│  │  (localhost:8233)│              │ (VIN Search Helper)     │                    │
│  └────────┬─────────┘              └────────────┬────────────┘                    │
│           │                                     │                                  │
└───────────┼─────────────────────────────────────┼──────────────────────────────────┘
            │                                     │
            │ 1. User types VIN in search box     │
            │    "1G1FB1S57D2286050"              │
            └────────────────────────┬────────────┘
                                     │
                                     │ 2. User presses Enter
                                     │    (Form submission detected)
                                     │
                                     ▼
                        ┌────────────────────────┐
                        │  Extension Intercepts  │
                        │  Search Submission     │
                        │  - Validates VIN       │
                        │  - Matches pattern     │
                        └────────────┬───────────┘
                                     │
                                     │ 3. HTTP POST Request
                                     │    /api/tokenize
                                     │    Body: {"vin": "1G1FB1S57D2286050"}
                                     │    Header: Authorization: Bearer poc-token-123
                                     │
        ┌────────────────────────────┼────────────────────────────┐
        │                            │                            │
        │    (CORS-enabled request)  │                            │
        │    chrome-extension://     │                            │
        │                            ▼                            │
        │            ┌──────────────────────────┐                 │
        │            │   Backend Service        │                 │
        │            │   (localhost:8082)       │                 │
        │            │   ⚠️ HTTP (INSECURE)     │                 │
        │            │                          │                 │
        │            │  - Validates JWT token   │                 │
        │            │  - Checks VIN format     │                 │
        │            └────────────┬─────────────┘                 │
        │                         │                               │
        │         4. HMAC-SHA256 Tokenization                     │
        │            - Secret Key: (server-side only)            │
        │            - Algorithm: HMAC-SHA256                     │
        │            - Input: "1G1FB1S57D2286050"                 │
        │            - Output: "a3f8b2c9e1d4..."                  │
        │                         │                               │
        │            ┌────────────▼─────────────┐                 │
        │            │  Response (HTTP 200 OK)  │                 │
        │            │  ⚠️ NOT ENCRYPTED        │                 │
        │            │  {                       │                 │
        │            │    "token": "a3f8b2c9..." │                 │
        │            │  }                       │                 │
        │            └────────────┬─────────────┘                 │
        │                         │                               │
        └────────────────────────┼────────────────────────────────┘
                                 │
                                 │ 5. HTTP Response (CORS-enabled)
                                 │
        ┌────────────────────────┼────────────────────────────────┐
        │                        ▼                                 │
        │  ┌───────────────────────────────────────┐              │
        │  │  Extension Processes Response         │              │
        │  │  - Receives token: "a3f8b2c9e1d4..."  │              │
        │  │  - Replaces VIN with tokenized format │              │
        │  │  - Creates new search query           │              │
        │  └────────────┬────────────────────────┬─┘              │
        │               │                        │                │
        │               │ 6. Navigate to search  │                │
        │               │    with token          │                │
        │               │                        ▼                │
        │               │         ┌─────────────────────────┐    │
        │               │         │  Temporal UI Search     │    │
        │               │         │  URL changes to:        │    │
        │               │         │  ?query=VinToken="...   │    │
        │               │         │  (NO PLAIN VIN)         │    │
        │               │         └─────────────────────────┘    │
        │               │                                         │
        └───────────────┼─────────────────────────────────────────┘
                        │
                        └─► Search results displayed with tokenized query
                            (Original VIN never visible in UI or URLs)
```

## Security Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                    BROWSER EXTENSION LAYER                  │
│                                                             │
│  ✓ Detects VIN pattern (17 chars)                          │
│  ✓ Validates format before submission                      │
│  ✓ Sends to backend for tokenization                       │
│  ✗ Does NOT store or process secret key                    │
│  ✗ Does NOT have crypto algorithm                          │
└──────────────────────┬──────────────────────────────────────┘
                       │
                       │ HTTPS (Browser → Backend)
                       │ Encrypted Network Transport
                       │ JWT Token Authentication
                       │
┌──────────────────────▼──────────────────────────────────────┐
│                   BACKEND SERVICE LAYER                     │
│                                                             │
│  ✓ Validates JWT token (poc-token-123)                     │
│  ✓ Performs HMAC-SHA256 tokenization                       │
│  ✓ Secret key stored in server configuration (NOT in code) │
│  ✓ Returns only token to client                            │
│  ✗ Never sends secret key to client                        │
│  ✗ Never sends plain VIN back                              │
└──────────────────────┬──────────────────────────────────────┘
                       │
                       │ HTTPS (Backend → Temporal UI)
                       │ Token-based search
                       │
┌──────────────────────▼──────────────────────────────────────┐
│                  TEMPORAL UI (Search Engine)                │
│                                                             │
│  • Receives: VinToken="a3f8b2c9e1d4..."                    │
│  • Performs search using token                             │
│  • Never sees plain VIN                                    │
│  • Provides compliance-friendly audit logs                 │
└─────────────────────────────────────────────────────────────┘
```

## Data Flow Summary

### Step 1: User Input
```
┌─────────────────────────────────────┐
│ User enters VIN in Temporal UI       │
│ "1G1FB1S57D2286050" (17 chars)       │
│ (PLAINTEXT - only in user's browser) │
└─────────────────────────────────────┘
```

### Step 2: Interception & Validation
```
┌──────────────────────────────────────────────┐
│ Extension intercepts before submission        │
│ Validates against VIN pattern:               │
│ /^[A-HJ-NPR-Z0-9]{17}$/                      │
│ (Excludes I, O, Q characters)                │
└──────────────────────────────────────────────┘
```

### Step 3: Backend Tokenization
```
┌──────────────────────────────────────────────┐
│ Backend receives VIN                          │
│ Applies: token = HMAC-SHA256(secret, vin)    │
│ Returns: 64-char hex token                    │
│ "a3f8b2c9e1d4f5a6b7c8d9e0f1a2b3c4..."        │
└──────────────────────────────────────────────┘
```

### Step 4: Token-Based Search
```
┌──────────────────────────────────────────────┐
│ Extension replaces VIN with token             │
│ Navigates to search URL:                      │
│ /namespaces/default/workflows?                │
│ query=VinToken="a3f8b2c9e1d4..."             │
│                                               │
│ Result: Plain VIN NEVER appears in:          │
│ - URL                                         │
│ - Logs                                        │
│ - Browser history                            │
│ - Network requests                           │
└──────────────────────────────────────────────┘
```

## Security Properties

| Property | How It's Achieved |
|---|---|
| **Plaintext Never Exposed** | Extension intercepts, backend tokenizes, only token in URLs |
| **One-Way Tokenization** | HMAC-SHA256 is cryptographic hash, irreversible |
| **Deterministic Tokens** | Same VIN always produces same token (enables search) |
| **Secret Key Protection** | Stored server-side only, never sent to client |
| **Authentication** | JWT token validates client requests |
| **Transport Security** | HTTPS/CORS for browser extension communication |
| **Privacy Compliance** | Audit logs show token searches, not VINs |

## Configuration & Secrets

```
BACKEND SERVICE (.env or application.properties)
├── tokenization.secret.key = "your-secret-key-32-chars-minimum"
│   (Required for token generation)
│   (Never shared with client)
└── server.port = 8082

BROWSER EXTENSION (popup configuration)
├── backendUrl = "http://localhost:8082"
│   (Public, no sensitive data)
└── jwtToken = "poc-token-123"
    (POC only - use OAuth in production)
```

## CORS & Cross-Origin Setup

```
Browser Extension                Backend Service
(chrome-extension://...)  ←---→  (localhost:8082)
                          CORS
                     Allowed Origins:
                     - chrome-extension://*
                     - moz-extension://*
                     - http://localhost:*
                     
Allowed Methods: GET, POST, OPTIONS
Allowed Headers: * (including Authorization)
```

## ⚠️ SECURITY VULNERABILITIES - HTTP Communication

### Current State: INSECURE
The communication between the browser extension and backend service uses **unencrypted HTTP**, which exposes sensitive data to multiple attacks:

### Attack Vectors

**1. Man-in-the-Middle (MITM) Attack**
```
Attacker on network intercepts HTTP traffic:
├── Sees raw VIN before tokenization: "1G1FB1S57D2286050"
├── Sees authentication token: "poc-token-123"
├── Can replay requests
└── Can forge responses
```

**2. Network Sniffing**
```
On shared networks (WiFi, corporate network):
├── Unencrypted HTTP traffic is visible
├── VIN data exposed in plaintext
├── Secret key could be compromised if transmitted
└── Authentication tokens captured
```

**3. Credential Capture**
```
JWT token stored in extension:
├── Transmitted in Authorization header over HTTP
├── Visible to any network packet analyzer
├── Can be reused by attacker
└── No per-request encryption
```

### Risk Assessment

| Risk | Impact | Likelihood |
|---|---|---|
| VIN plaintext exposure during transit | **CRITICAL** - PII data breach | High on non-local networks |
| Token theft & unauthorized API access | **HIGH** - Attacker can tokenize any VIN | Medium |
| Token replay attacks | **MEDIUM** - Duplicate tokenizations | Medium |
| Extension configuration exposure | **MEDIUM** - Backend URL and token visible | High on shared networks |

### Recommended Security Fixes

#### 1. Enable HTTPS on Backend Service

**Add to application.properties:**
```properties
server.ssl.enabled=true
server.ssl.key-store=classpath:keystore.p12
server.ssl.key-store-password=your-password
server.ssl.key-store-type=PKCS12
server.ssl.key-alias=tomcat
```

**Update backend URL in extension:**
```javascript
// Current (INSECURE):
const DEFAULT_CONFIG = {
  backendUrl: 'http://localhost:8082',  // ❌ HTTP
  jwtToken: 'poc-token-123'
};

// Fixed (SECURE):
const DEFAULT_CONFIG = {
  backendUrl: 'https://localhost:8082',  // ✅ HTTPS
  jwtToken: 'poc-token-123'
};
```

#### 2. Replace POC JWT Token with OAuth 2.0

**Current vulnerability:**
- Static token "poc-token-123" transmitted over HTTP
- No expiration, can be reused indefinitely
- Stored in browser extension (readable)

**Recommended: Use OAuth 2.0 Authorization Code Flow**
```
Browser Extension:
├── Redirects to authorization server
├── User grants permission
├── Receives short-lived access token
├── Token automatically refreshed
└── No static credentials stored
```

#### 3. Use CORS with HTTPS

**Update CORS configuration:**
```java
@Bean
public WebMvcConfigurer corsConfigurer() {
    return new WebMvcConfigurer() {
        @Override
        public void addCorsMappings(CorsRegistry registry) {
            registry.addMapping("/api/**")
                .allowedOriginPatterns(
                    "https://chrome-extension://*",  // ✅ HTTPS
                    "https://moz-extension://*",     // ✅ HTTPS
                    "https://localhost:*"            // ✅ HTTPS
                )
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
        }
    };
}
```

#### 4. Add Rate Limiting & API Key Management

**Prevent token abuse:**
```java
@RestController
@RateLimiter(limit = "100 per minute")
@RequestMapping("/api/tokenize")
public class TokenizationController {
    // Rate limiting prevents brute force attacks
}
```

#### 5. Implement Certificate Pinning (Extension)

**In content.js, add certificate pinning:**
```javascript
// Verify backend certificate fingerprint
const expectedCertFingerprint = "sha256/...";
const response = await fetch(url, {
  method: 'POST',
  // Check certificate on successful connection
});
```

#### 6. Add Request/Response Encryption (Defense in Depth)

Even with HTTPS, add end-to-end encryption:
```javascript
// Extension encrypts VIN before sending
const encryptedVin = encrypt(vin, publicKey);
const response = await fetch(url, {
  body: JSON.stringify({ encryptedVin })
});

// Backend decrypts using private key
```

### Security Improvement Roadmap

**Phase 1 (Immediate):**
- [ ] Enable HTTPS with self-signed certificate (dev)
- [ ] Update extension to use HTTPS URLs
- [ ] Add HSTS headers to backend

**Phase 2 (Short-term):**
- [ ] Replace JWT token with OAuth 2.0
- [ ] Implement rate limiting
- [ ] Add request signing

**Phase 3 (Production):**
- [ ] Use CA-signed certificates (not self-signed)
- [ ] Implement certificate pinning in extension
- [ ] Add end-to-end encryption
- [ ] Enable API key rotation
- [ ] Implement audit logging

### Compliance Impact

**Current State (HTTP):**
- ❌ NOT GDPR compliant (no encryption in transit)
- ❌ NOT PCI-DSS compliant (unencrypted PII)
- ❌ NOT HIPAA compliant (unsecured health data)

**After HTTPS Implementation:**
- ✅ GDPR compliant (encrypted in transit)
- ✅ PCI-DSS compliant (encrypted PII)
- ✅ HIPAA compliant (encrypted health data)

## Privacy Compliance Flow

```
User VIN Search Journey:
├── 1. Plain VIN entered in UI (only in browser memory)
├── 2. Intercepted before submission
├── 3. Sent to backend (HTTPS encrypted)
├── 4. Backend tokenizes (secret key applied)
├── 5. Token returned to client
├── 6. Plain VIN discarded by extension
├── 7. Search performed with token
└── 8. Audit logs show only token, never plain VIN

Result: GDPR/HIPAA/Privacy Compliance ✓
        Workflow Search Functionality ✓
```
