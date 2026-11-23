import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Observable, tap } from 'rxjs';
import { API_URL } from '../config';
import { LoginRespuesta, Rol } from '../modelos/usuario';

const CLAVE_SESION = 'motorsur.sesion';

@Injectable({ providedIn: 'root' })
export class AuthServicio {
  private readonly http = inject(HttpClient);

  /** La sesión (token + usuario) o null si nadie ha iniciado sesión. */
  readonly sesion = signal<LoginRespuesta | null>(this.leerSesion());
  readonly estaLogueado = computed(() => this.sesion() !== null);
  readonly token = computed(() => this.sesion()?.token ?? null);
  readonly usuario = computed(() => this.sesion()?.usuario ?? null);

  login(email: string, password: string): Observable<LoginRespuesta> {
    return this.http
      .post<LoginRespuesta>(`${API_URL}/auth/login`, { email, password })
      .pipe(tap((respuesta) => this.guardar(respuesta)));
  }

  salir(): void {
    localStorage.removeItem(CLAVE_SESION);
    this.sesion.set(null);
  }

  tieneRol(...roles: Rol[]): boolean {
    const usuario = this.usuario();
    return usuario !== null && roles.includes(usuario.rol);
  }

  private guardar(respuesta: LoginRespuesta): void {
    localStorage.setItem(CLAVE_SESION, JSON.stringify(respuesta));
    this.sesion.set(respuesta);
  }

  private leerSesion(): LoginRespuesta | null {
    try {
      const texto = localStorage.getItem(CLAVE_SESION);
      return texto ? (JSON.parse(texto) as LoginRespuesta) : null;
    } catch {
      return null;
    }
  }
}
