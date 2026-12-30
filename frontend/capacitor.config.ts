import type { CapacitorConfig } from '@capacitor/cli';

/**
 * Capacitor configuration for EcoTrackAI Android app.
 *
 * webDir: Angular build output — must match angular.json outputPath + '/browser'
 * androidScheme: 'https' ensures all web content uses HTTPS scheme on Android,
 * which is required for modern Android security policies and Play Store approval.
 */
const config: CapacitorConfig = {
  appId: 'com.ecotrack.ai',
  appName: 'EcoTrackAI',

  // Angular 21 build output — browser subfolder is Angular 17+ behavior
  webDir: 'dist/ecotrack-ui/browser',

  server: {
    androidScheme: 'https',
    cleartext: false,
    // hostname is optional but helps with cookie/storage scoping
    hostname: 'ecotrack.ai'
  },

  // Android-specific overrides
  android: {
    allowMixedContent: false,
    captureInput: false,
    webContentsDebuggingEnabled: false // Set to true during development only
  }
};

export default config;