import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthSession } from './auth-session';

export const requireSession: CanActivateFn = async () => {
  const session = inject(AuthSession);
  const router = inject(Router);
  const token = await session.accessToken().catch(() => null);
  return token !== null || router.createUrlTree(['/login']);
};

export const requireGuest: CanActivateFn = async () => {
  const session = inject(AuthSession);
  const router = inject(Router);
  const token = await session.accessToken().catch(() => null);
  return token === null || router.createUrlTree(['/']);
};
