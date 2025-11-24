# Temporal VIN Search Helper - Browser Extension

A browser extension that automatically tokenizes VIN searches in the Temporal UI to maintain privacy compliance.

## Features

- Automatically detects VIN patterns (17 alphanumeric characters) in Temporal UI search
- Tokenizes VINs via the backend API before searching
- Configurable backend URL and authentication token
- Works with Chrome and Firefox (Manifest V3 compatible)
- No plaintext VINs are sent to Temporal

## Installation

### Chrome

1. Open Chrome and navigate to `chrome://extensions/`
2. Enable "Developer mode" (toggle in the top right)
3. Click "Load unpacked"
4. Select the `extension/` directory from this project
5. The extension icon should appear in your browser toolbar

### Firefox

1. Open Firefox and navigate to `about:debugging`
2. Click "This Firefox" in the left sidebar
3. Click "Load Temporary Add-on"
4. Navigate to the `extension/` directory and select `manifest.json`
5. The extension will be loaded temporarily (until Firefox is restarted)

For permanent installation in Firefox, the extension needs to be signed by Mozilla or installed as a developer extension.

## Configuration

1. Click the extension icon in your browser toolbar
2. Configure the following settings:
   - **Backend URL**: URL of the tokenization service (default: `http://localhost:8082`)
   - **JWT Token**: Authentication token for the API (default: `poc-token-123`)
3. Click "Save Configuration"

## Usage

1. Ensure the backend service is running on port 8082
2. Navigate to Temporal UI at `http://localhost:8233`
3. In the search field, enter a VIN (e.g., `1HGBH41JXMN109186`)
4. The extension will automatically:
   - Detect the VIN pattern
   - Call the backend API to tokenize it
   - Redirect to search results using `VinToken="<token>"`
5. No plaintext VIN is sent to Temporal

## Development

### Building

```bash
npm run build
```

This validates the manifest and checks for required files.

### Packaging

```bash
npm run zip
```

This creates a `temporal-vin-search-helper.zip` file that can be distributed.

### Testing

1. Make changes to the extension files
2. In Chrome: Go to `chrome://extensions/` and click the refresh icon on the extension card
3. In Firefox: Click "Reload" in `about:debugging`

## File Structure

```
extension/
├── manifest.json       # Extension manifest (Manifest V3)
├── content.js          # Content script for VIN detection and interception
├── popup.html          # Configuration popup UI
├── popup.js            # Popup logic and storage handling
├── styles.css          # Popup styling
├── package.json        # Build scripts
├── build.js            # Build validation script
└── README.md           # This file
```

## Security Notes

⚠️ **This is a POC implementation**

- Uses a simple static JWT token for authentication
- No token refresh or expiration handling
- In production, implement:
  - Proper OAuth 2.0 flow
  - Secure token storage
  - Token refresh mechanism
  - API key rotation
  - Content Security Policy (CSP) headers

## Troubleshooting

### Extension doesn't detect VINs

- Ensure the VIN is exactly 17 characters
- VINs exclude letters I, O, and Q
- Check browser console for errors (F12 → Console)

### Backend connection fails

- Verify backend service is running: `curl http://localhost:8082/api/tokenize/health`
- Check CORS configuration in backend service
- Ensure the backend URL in extension settings is correct

### Changes not taking effect

- Reload the extension after making changes
- Clear browser cache if necessary
- Check for JavaScript errors in the console

## Browser Compatibility

- **Chrome**: Version 88+ (Manifest V3 support)
- **Firefox**: Version 109+ (Manifest V3 support)
- **Edge**: Version 88+ (Chromium-based)
- **Safari**: Not currently supported (requires conversion to Safari extension format)

## License

Apache 2.0 - See main project LICENSE file
