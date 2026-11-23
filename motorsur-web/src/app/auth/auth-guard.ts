import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthServicio } from '../servicios/auth-servicio';

/** Solo deja pasar a las pantallas internas si ya se inició sesión. */
export const authGuard: CanActivateFn = () => {
  const auth = inject(AuthServicio);
  const router = inject(Router);
  return auth.estaLogueado() ? true : router.createUrlTree(['/login']);
};
