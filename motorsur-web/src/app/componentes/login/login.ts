import { Component, inject, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthServicio } from '../../servicios/auth-servicio';
import { mensajeDeError } from '../../servicios/error-http';

@Component({
  selector: 'app-login',
  imports: [ReactiveFormsModule],
  styleUrl: './login.css',
  templateUrl: './login.html',
})
export class Login {
  private readonly auth = inject(AuthServicio);
  private readonly router = inject(Router);

  protected readonly formulario = new FormGroup({
    email: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.email],
    }),
    password: new FormControl('', { nonNullable: true, validators: [Validators.required] }),
  });

  protected readonly enviando = signal(false);
  protected readonly error = signal<string | null>(null);

  // Cuentas de prueba que carga el backend (clave 1234)
  protected readonly cuentas = [
    { rol: 'Recepcionista', email: 'recepcion@motorsur.pe' },
    { rol: 'Mecánico', email: 'mecanico@motorsur.pe' },
    { rol: 'Administrador', email: 'admin@motorsur.pe' },
  ];

  protected usarCuenta(email: string): void {
    this.formulario.setValue({ email, password: '1234' });
    this.error.set(null);
  }

  protected ingresar(): void {
    if (this.formulario.invalid) {
      this.formulario.markAllAsTouched();
      return;
    }
    this.enviando.set(true);
    this.error.set(null);
    const { email, password } = this.formulario.getRawValue();
    this.auth.login(email, password).subscribe({
      next: () => this.router.navigate(['/ordenes']),
      error: (err: unknown) => {
        this.error.set(mensajeDeError(err).mensaje);
        this.enviando.set(false);
      },
    });
  }
}
