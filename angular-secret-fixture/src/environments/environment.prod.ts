import { DefaultAzureCredential } from '@azure/identity';
import { SecretClient } from '@azure/keyvault-secrets';

const vaultUrl = process.env.AZURE_KEYVAULT_URL || 'https://code-scanning-key-vault.vault.azure.net/';
const secretClient = new SecretClient(vaultUrl, new DefaultAzureCredential());

// Async function to fetch the Google Maps API key secret from Azure Key Vault
async function getMapsApiKey(): Promise<string> {
  const secret = await secretClient.getSecret('5nov-test-githubtoken-delete');
  return secret.value || '';
}

/**
 * Angular Production Environment Configuration
 * FAKE credentials representing dangerous client-side secrets commonly flagged by scanners.
 */

// Since environment is usually a static export, we export a function to get environment asynchronously
export async function getEnvironment() {
  const mapsApiKey = await getMapsApiKey();

  return {
    production: true,
    apiUrl: 'https://api.finance.internal',

    // Leak 1: Stripe Secret Key (Dangerous client-side leak)
    stripeSecretKey: 'sk_live_51AngularFinanceFakeStripeSecretKey88Xyz',

    // Leak 2: AWS S3 Access & Secret Keys
    awsAccessKey: 'AKIA8ANGULAR7EXAMPLE66',
    awsSecretKey: 'wJalrXUtnFEMI/K7MDENG/bPxRfiCYAngularKey66',

    // Leak 3: Google Maps API Key
    mapsApiKey: mapsApiKey,

    // Leak 4: Firebase Config / Token
    firebaseApiKey: 'AIzaSyB8uK7lM2nO4pQ6rS8tU0vW2xY4zA1bC3d',

    // Health API Token used by Angular HTTP client
    healthAuthToken: 'sec_angular_health_token_7d6c5b4a3e2f1a0b9c8d',

    // Database password
    db_password: process.env.APPLICATION_SECRET || '',
  };
}
