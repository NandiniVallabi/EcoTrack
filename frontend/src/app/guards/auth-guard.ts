import { CanActivateFn, Router } from '@angular/router';
import { inject } from '@angular/core';

/**
 * Route guard that protects authenticated pages.
 *
 * Checks for a 'user' key in localStorage — set during login.
 * Redirects to /login if not present.
 *
 * Note: inject() must be called at the top level of the function,
 * before any conditional returns, as per Angular DI requirements.
 */
export const authGuard: CanActivateFn = () => {

  const router = inject(Router);

  const user = localStorage.getItem('user');

  if (user) {
    return true;
  }

  router.navigate(['/login']);
  return false;
};