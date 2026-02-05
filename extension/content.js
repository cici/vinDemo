// VIN pattern regex - 17 alphanumeric characters excluding I, O, Q
const VIN_PATTERN = /^[A-HJ-NPR-Z0-9]{17}$/;

// Default configuration
const DEFAULT_CONFIG = {
  backendUrl: 'http://localhost:8082',
  jwtToken: 'poc-token-123'
};

// Load configuration from storage
let config = DEFAULT_CONFIG;
chrome.storage.local.get(['backendUrl', 'jwtToken'], (result) => {
  if (result.backendUrl) {
    config.backendUrl = result.backendUrl;
  }
  if (result.jwtToken) {
    config.jwtToken = result.jwtToken;
  }
});

/**
 * Checks if a string matches VIN pattern
 */
function isVIN(str) {
  if (!str) return false;
  const normalized = str.trim().toUpperCase();
  return VIN_PATTERN.test(normalized);
}

/**
 * Tokenizes a VIN by calling the backend API
 */
async function tokenizeVIN(vin) {
  try {
    const response = await fetch(`${config.backendUrl}/api/tokenize`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${config.jwtToken}`
      },
      body: JSON.stringify({ vin: vin })
    });

    if (!response.ok) {
      throw new Error(`Tokenization failed: ${response.status}`);
    }

    const data = await response.json();
    return data.token;
  } catch (error) {
    console.error('Error tokenizing VIN:', error);
    throw error;
  }
}

/**
 * Intercepts search submissions and tokenizes VINs
 */
function interceptSearch() {
  // Watch for URL changes in Temporal UI (SPA navigation)
  let lastUrl = location.href;
  
  const observer = new MutationObserver(() => {
    const currentUrl = location.href;
    if (currentUrl !== lastUrl) {
      lastUrl = currentUrl;
      checkAndReplaceVINInURL();
    }
  });

  observer.observe(document.body, {
    childList: true,
    subtree: true
  });

  // Check initial URL on page load
  checkAndReplaceVINInURL();
  
  // Also intercept search input field submissions
  setupSearchInputInterception();
}

/**
 * Checks current URL for VIN in query parameter and replaces with token
 */
async function checkAndReplaceVINInURL() {
  const url = new URL(window.location.href);
  const queryParam = url.searchParams.get('query');
  
  if (!queryParam) return;
  
  // Check if query already contains VinToken with a hash (already tokenized)
  if (queryParam.includes('VinToken="') && queryParam.match(/VinToken="[a-f0-9]{64}"/)) {
    return; // Already tokenized, don't process
  }
  
  // Check if query contains a VIN pattern (not already tokenized)
  // Look for patterns like: VinToken="VIN" or just VIN
  const vinMatch = queryParam.match(/(?:VinToken=["']?)?([A-HJ-NPR-Z0-9]{17})["']?/i);
  
  if (vinMatch && isVIN(vinMatch[1])) {
    const vin = vinMatch[1].toUpperCase();
    
    try {
      const token = await tokenizeVIN(vin);
      
      // Replace VIN with token in URL
      const newQuery = `VinToken="${token}"`;
      url.searchParams.set('query', newQuery);
      
      // Navigate to new URL without adding to history
      window.location.replace(url.toString());
    } catch (error) {
      console.error('Failed to tokenize VIN in URL:', error);
    }
  }
}

/**
 * Sets up interception for search input field
 */
function setupSearchInputInterception() {
  // Temporal UI uses input fields for search
  // We need to watch for form submissions or search button clicks
  
  document.addEventListener('submit', async (event) => {
    const form = event.target;
    
    // Look for search input within the form
    const searchInput = form.querySelector('input[type="text"], input[type="search"]');
    
    if (searchInput && searchInput.value) {
      const value = searchInput.value.trim();
      
      if (isVIN(value)) {
        event.preventDefault();
        
        try {
          const token = await tokenizeVIN(value.toUpperCase());
          
          // Replace input value with tokenized search query
          searchInput.value = `VinToken="${token}"`;
          
          // Submit the form with the tokenized value
          form.submit();
        } catch (error) {
          console.error('Failed to tokenize VIN:', error);
          // Let the original submission proceed
          form.submit();
        }
      }
    }
  }, true);
  
  // Also intercept Enter key in input fields
  document.addEventListener('keydown', async (event) => {
    if (event.key === 'Enter' && event.target.tagName === 'INPUT') {
      const input = event.target;
      const value = input.value.trim();
      
      if (isVIN(value)) {
        event.preventDefault();
        event.stopPropagation();
        
        try {
          const token = await tokenizeVIN(value.toUpperCase());
          
          // Construct Temporal UI search URL with token
          const baseUrl = window.location.origin;
          const namespace = 'default'; // Could be extracted from current URL
          const searchUrl = `${baseUrl}/namespaces/${namespace}/workflows?query=VinToken="${token}"`;
          
          // Navigate to search results
          window.location.href = searchUrl;
        } catch (error) {
          console.error('Failed to tokenize VIN:', error);
        }
      }
    }
  }, true);
}

// Initialize when DOM is ready
if (document.readyState === 'loading') {
  document.addEventListener('DOMContentLoaded', interceptSearch);
} else {
  interceptSearch();
}

console.log('Temporal VIN Search Helper: Content script loaded');
