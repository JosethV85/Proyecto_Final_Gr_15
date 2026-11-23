import { Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { AbstractControl, FormControl, FormGroup, ReactiveFormsModule, ValidationErrors, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { Cliente } from '../../modelos/cliente';
import { Mecanico } from '../../modelos/mecanico';
import { Vehiculo } from '../../modelos/vehiculo';
import { ClienteServicio } from '../../servicios/cliente-servicio';
import { ErrorVisible, mensajeDeError } from '../../servicios/error-http';
import { MecanicoServicio } from '../../servicios/mecanico-servicio';
import { OrdenServicio } from '../../servicios/orden-servicio';

/** Fecha de hoy como "aaaa-mm-dd" en la hora local (formato de <input type="date">). */
function hoyIso(): string {
  const d = new Date();
  const mes = String(d.getMonth() + 1).padStart(2, '0');
  const dia = String(d.getDate()).padStart(2, '0');
  return `${d.getFullYear()}-${mes}-${dia}`;
}

/** La fecha estimada de entrega no puede ser anterior a hoy. */
function fechaNoPasada(control: AbstractControl): ValidationErrors | null {
  const valor = control.value as string;
  return valor && valor < hoyIso() ? { fechaPasada: true } : null;
}

@Component({
  selector: 'app-orden-form',
  imports: [ReactiveFormsModule, RouterLink],
  styleUrl: './orden-form.css',
  templateUrl: './orden-form.html',
})
export class OrdenForm {
  private readonly clienteServicio = inject(ClienteServicio);
  private readonly mecanicoServicio = inject(MecanicoServicio);
  private readonly ordenServicio = inject(OrdenServicio);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);

  protected readonly hoy = hoyIso();
  protected readonly clientes = signal<Cliente[]>([]);
  protected readonly vehiculos = signal<Vehiculo[]>([]);
  protected readonly mecanicos = signal<Mecanico[]>([]);
  protected readonly enviando = signal(false);
  protected readonly errorApi = signal<ErrorVisible | null>(null);

  protected readonly formulario = new FormGroup({
    clienteId: new FormControl<number | null>(null, Validators.required),
    vehiculoId: new FormControl<number | null>(null, Validators.required),
    mecanicoId: new FormControl<number | null>(null, Validators.required),
    fechaEstimadaEntrega: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, fechaNoPasada],
    }),
    descripcion: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.minLength(10), Validators.maxLength(500)],
    }),
  });

  constructor() {
    this.clienteServicio.listar().subscribe({
      next: (lista) => this.clientes.set(lista),
      error: (err: unknown) => this.errorApi.set(mensajeDeError(err)),
    });
    this.mecanicoServicio.listar().subscribe({
      next: (lista) => this.mecanicos.set(lista),
      error: (err: unknown) => this.errorApi.set(mensajeDeError(err)),
    });

    // Al elegir un cliente se cargan solo sus vehículos
    this.formulario.controls.clienteId.valueChanges
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((clienteId) => {
        this.formulario.controls.vehiculoId.reset(null);
        this.vehiculos.set([]);
        if (clienteId !== null) {
          this.clienteServicio.vehiculosDe(clienteId).subscribe({
            next: (lista) => this.vehiculos.set(lista),
            error: (err: unknown) => this.errorApi.set(mensajeDeError(err)),
          });
        }
      });
  }

  /** ¿El control tiene un error que ya se puede mostrar? */
  protected invalido(nombre: keyof typeof this.formulario.controls): boolean {
    const control = this.formulario.controls[nombre];
    return control.invalid && (control.touched || control.dirty);
  }

  protected guardar(): void {
    if (this.formulario.invalid) {
      this.formulario.markAllAsTouched();
      return;
    }
    const valores = this.formulario.getRawValue();
    this.enviando.set(true);
    this.errorApi.set(null);
    this.ordenServicio
      .crear({
        vehiculoId: valores.vehiculoId as number,
        mecanicoId: valores.mecanicoId as number,
        fechaEstimadaEntrega: valores.fechaEstimadaEntrega,
        descripcion: valores.descripcion.trim(),
      })
      .subscribe({
        next: (orden) => this.router.navigate(['/ordenes', orden.id]),
        error: (err: unknown) => {
          this.errorApi.set(mensajeDeError(err));
          this.enviando.set(false);
        },
      });
  }
}
