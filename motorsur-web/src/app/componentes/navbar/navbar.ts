import { Component, computed, inject } from '@angular/core';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';
import { AuthServicio } from '../../servicios/auth-servicio';

@Component({
  selector: 'app-navbar',
  imports: [RouterLink, RouterLinkActive],
  styleUrl: './navbar.css',
  templateUrl: './navbar.html',
})
export class Navbar {
  protected readonly auth = inject(AuthServicio);
  private readonly router = inject(Router);

  // Solo el administrador y la recepcionista registran órdenes
  protected readonly puedeCrear = computed(() => this.auth.tieneRol('ADMIN', 'RECEPCIONISTA'));

  protected salir(): void {
    this.auth.salir();
    this.router.navigate(['/login']);
  }
}
