# Extension Icons

The extension manifest references three icon sizes:
- `icon16.png` - 16x16 pixels (toolbar icon)
- `icon48.png` - 48x48 pixels (extensions management page)
- `icon128.png` - 128x128 pixels (Chrome Web Store)

## Current Status

Icon files are **optional** and not included in this POC implementation. The extension will function without them, but will use the browser's default extension icon.

## Adding Custom Icons

To add custom icons:

1. Create PNG images at the specified sizes (16x16, 48x48, 128x128)
2. Name them `icon16.png`, `icon48.png`, and `icon128.png`
3. Place them in the `extension/` directory
4. The manifest is already configured to use them

### Design Suggestions

For a VIN tokenization/privacy extension, consider:
- A shield icon (representing security/privacy)
- A lock icon (representing data protection)
- A key icon (representing tokenization)
- Colors: Blue (#4a90e2) for trust, or green for compliance

### Quick Icon Generation

You can use online tools to generate placeholder icons:
- https://favicon.io/favicon-generator/
- https://www.favicon-generator.org/
- Or use a simple colored square with initials "VT" (VIN Tokenizer)

## For Production

For a production extension published to browser stores, high-quality icons are required:
- Chrome Web Store requires at least a 128x128 icon
- Icons should be professional and clearly represent the extension's purpose
- Follow browser-specific icon guidelines
