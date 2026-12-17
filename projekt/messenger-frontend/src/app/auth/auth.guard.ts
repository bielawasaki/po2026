import { inject } from '@angular/core';
import { Router } from '@angular/router';
import type { CanActivateFn } from '@angular/router';

import { AuthService } from './auth.service';

export const authGuard: CanActivateFn = async () => {
  const auth = inject(AuthService);
  const router = inject(Router);

  try {
    if (await auth.verifySession()) {
      return true;
    }
    return router.createUrlTree(['/login']);
  } catch {
    return router.createUrlTree(['/login'], {
      queryParams: { retrySession: '1' },
    });
  }
};
