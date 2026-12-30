import { ApplicationConfig } from '@angular/core';
import { provideHttpClient, withFetch } from '@angular/common/http';
import { provideRouter, withHashLocation } from '@angular/router';

import { routes } from './app.routes';

/**
 * Root application configuration.
 *
 * - withFetch(): uses the native Fetch API instead of XMLHttpRequest,
 *   which works better with Capacitor's network layer on Android.
 * - withHashLocation(): uses hash-based routing (#/route) which works
 *   correctly on Netlify without server-side redirect rules.
 *   Note: _redirects file also handles this for HTML5 routing mode.
 */
export const appConfig: ApplicationConfig = {
  providers: [
    provideHttpClient(withFetch()),
    provideRouter(routes)
  ]
};
