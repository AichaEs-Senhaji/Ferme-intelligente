import { CanActivateFn, Router } from '@angular/router';
import { inject } from '@angular/core';
import { AuthService } from '../services/auth.service';

export const authGuard: CanActivateFn = () => {
  let authService = inject(AuthService);
  let router = inject(Router);

  if (authService.hasToken()) {
    return true;
  }

  return router.createUrlTree(['/login']);
};