import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, from, switchMap, throwError } from 'rxjs';
import { AuthSession } from './auth-session';

export const bearerInterceptor: HttpInterceptorFn = (request, next) => {
  if (!request.url.startsWith('/api/') || request.url.startsWith('/api/auth/')) {
    return next(request);
  }

  const session = inject(AuthSession);
  const router = inject(Router);

  return from(session.accessToken()).pipe(
    switchMap((token) => {
      if (!token) {
        void router.navigate(['/login']);
        return throwError(() => new HttpErrorResponse({ status: 401 }));
      }

      return next(request.clone({ setHeaders: { Authorization: `Bearer ${token}` } })).pipe(
        catchError((error: unknown) => {
          if (
            error instanceof HttpErrorResponse &&
            error.status === 401 &&
            session.invalidateIfCurrent(token)
          ) {
            void router.navigate(['/login']);
          }
          return throwError(() => error);
        }),
      );
    }),
  );
};
