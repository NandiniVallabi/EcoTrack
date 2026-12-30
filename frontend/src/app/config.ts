/**
 * Application environment configuration.
 *
 * DEPLOYMENT:
 * - Replace RAILWAY_BACKEND_URL with your actual Railway URL after deployment.
 * - Example: 'https://ecotrack-ai-production.up.railway.app'
 *
 * The Railway URL format is: https://<project-name>.up.railway.app
 * You get this from: Railway Dashboard → Your Service → Settings → Domains
 */
export const ENVIRONMENT = {
  production: true,
  apiBaseUrl: 'https://ecotrack-backend.up.railway.app'
};
