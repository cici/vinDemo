#!/usr/bin/env node

/**
 * Simple build script for the browser extension
 * Validates manifest and required files
 */

const fs = require('fs');
const path = require('path');

const REQUIRED_FILES = [
  'manifest.json',
  'content.js',
  'popup.html',
  'popup.js',
  'styles.css'
];

console.log('Building Temporal VIN Search Helper extension...\n');

// Check if all required files exist
let allFilesExist = true;
REQUIRED_FILES.forEach(file => {
  if (fs.existsSync(file)) {
    console.log(`✓ ${file}`);
  } else {
    console.error(`✗ ${file} - MISSING`);
    allFilesExist = false;
  }
});

if (!allFilesExist) {
  console.error('\n❌ Build failed: Missing required files');
  process.exit(1);
}

// Validate manifest.json
try {
  const manifest = JSON.parse(fs.readFileSync('manifest.json', 'utf8'));
  console.log(`\n✓ manifest.json is valid JSON`);
  console.log(`  - Name: ${manifest.name}`);
  console.log(`  - Version: ${manifest.version}`);
  console.log(`  - Manifest Version: ${manifest.manifest_version}`);
} catch (error) {
  console.error('\n❌ Build failed: Invalid manifest.json');
  console.error(error.message);
  process.exit(1);
}

// Check for optional icon files
const iconFiles = ['icon16.png', 'icon48.png', 'icon128.png'];
const missingIcons = iconFiles.filter(icon => !fs.existsSync(icon));
if (missingIcons.length > 0) {
  console.log(`\n⚠️  Warning: Missing optional icon files: ${missingIcons.join(', ')}`);
  console.log('   The extension will work but won\'t have custom icons.');
}

console.log('\n✅ Build validation complete!');
console.log('\nTo package the extension, run: npm run zip');
console.log('or manually create a zip with: zip -r extension.zip *');
