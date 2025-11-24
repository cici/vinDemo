// Default configuration values
const DEFAULT_CONFIG = {
  backendUrl: 'http://localhost:8082',
  jwtToken: 'poc-token-123'
};

// DOM elements
const configForm = document.getElementById('configForm');
const backendUrlInput = document.getElementById('backendUrl');
const jwtTokenInput = document.getElementById('jwtToken');
const resetBtn = document.getElementById('resetBtn');
const statusDiv = document.getElementById('status');

/**
 * Display status message
 */
function showStatus(message, isError = false) {
  statusDiv.textContent = message;
  statusDiv.className = `status ${isError ? 'error' : 'success'}`;
  statusDiv.classList.remove('hidden');
  
  // Auto-hide after 3 seconds
  setTimeout(() => {
    statusDiv.classList.add('hidden');
  }, 3000);
}

/**
 * Validate URL format
 */
function isValidUrl(string) {
  try {
    const url = new URL(string);
    return url.protocol === 'http:' || url.protocol === 'https:';
  } catch (_) {
    return false;
  }
}

/**
 * Load saved configuration from storage
 */
function loadConfiguration() {
  chrome.storage.local.get(['backendUrl', 'jwtToken'], (result) => {
    backendUrlInput.value = result.backendUrl || DEFAULT_CONFIG.backendUrl;
    jwtTokenInput.value = result.jwtToken || DEFAULT_CONFIG.jwtToken;
  });
}

/**
 * Save configuration to storage
 */
function saveConfiguration(event) {
  event.preventDefault();
  
  const backendUrl = backendUrlInput.value.trim();
  const jwtToken = jwtTokenInput.value.trim();
  
  // Validate URL
  if (!isValidUrl(backendUrl)) {
    showStatus('Invalid URL format. Please use http:// or https://', true);
    return;
  }
  
  // Validate token is not empty
  if (!jwtToken) {
    showStatus('JWT Token cannot be empty', true);
    return;
  }
  
  // Save to storage
  chrome.storage.local.set({
    backendUrl: backendUrl,
    jwtToken: jwtToken
  }, () => {
    if (chrome.runtime.lastError) {
      showStatus('Failed to save configuration: ' + chrome.runtime.lastError.message, true);
    } else {
      showStatus('Configuration saved successfully!');
      
      // Notify content scripts of configuration change
      chrome.tabs.query({ url: 'http://localhost:8233/*' }, (tabs) => {
        tabs.forEach(tab => {
          chrome.tabs.sendMessage(tab.id, {
            type: 'CONFIG_UPDATED',
            config: { backendUrl, jwtToken }
          }).catch(() => {
            // Ignore errors if content script is not ready
          });
        });
      });
    }
  });
}

/**
 * Reset to default configuration
 */
function resetConfiguration() {
  backendUrlInput.value = DEFAULT_CONFIG.backendUrl;
  jwtTokenInput.value = DEFAULT_CONFIG.jwtToken;
  
  chrome.storage.local.set(DEFAULT_CONFIG, () => {
    showStatus('Reset to default configuration');
  });
}

/**
 * Test connection to backend
 */
async function testConnection() {
  const backendUrl = backendUrlInput.value.trim();
  
  try {
    const response = await fetch(`${backendUrl}/api/tokenize/health`, {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json'
      }
    });
    
    if (response.ok) {
      showStatus('✓ Backend connection successful');
    } else {
      showStatus(`Backend returned status ${response.status}`, true);
    }
  } catch (error) {
    showStatus('✗ Cannot connect to backend: ' + error.message, true);
  }
}

// Event listeners
configForm.addEventListener('submit', saveConfiguration);
resetBtn.addEventListener('click', resetConfiguration);

// Optional: Add test connection button functionality if needed
// For now, we can add it to the blur event of backend URL
backendUrlInput.addEventListener('blur', () => {
  const url = backendUrlInput.value.trim();
  if (url && isValidUrl(url)) {
    // Could optionally test connection here
  }
});

// Load configuration when popup opens
document.addEventListener('DOMContentLoaded', loadConfiguration);
