import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { ESTADOS, ETIQUETA_ESTADO, EstadoOrden, Orden } from '../../modelos/orden';
import { ErrorVisible, mensajeDeError } from '../../servicios/error-http';
import { OrdenServicio } from '../../servicios/orden-servicio';
import { EstadoBadge } from '../estado-badge/estado-badge';

@Component({
  selector: 'app-orden-detalle',
  imports: [RouterLink, DatePipe, CurrencyPipe, ReactiveFormsModule, EstadoBadge],
  styleUrl: './orden-detalle.css',
  templateUrl: './orden-detalle.html',
})
export class OrdenDetalle implements OnInit {
  private readonly ruta = inject(ActivatedRoute);
  private readonly ordenServicio = inject(OrdenServicio);

  protected readonly etiqueta = ETIQUETA_ESTADO;
  protected readonly orden = signal<Orden | null>(null);
  protected readonly cargando = signal(true);
  protected readonly errorApi = signal<ErrorVisible | null>(null);
  protected readonly enviando = signal(false);

  /** El estado al que se puede avanzar (null si ya está ENTREGADO). */
  protected readonly siguiente = computed<EstadoOrden | null>(() => {
    const actual = this.orden()?.estado;
    if (!actual) return null;
    const indice = ESTADOS.indexOf(actual);
    return indice < ESTADOS.length - 1 ? ESTADOS[indice + 1] : null;
  });

  /** Los repuestos solo se registran mientras la orden está en diagnóstico o reparación. */
  protected readonly aceptaRepuestos = computed(() => {
    const estado = this.orden()?.estado;
    return estado === 'EN_DIAGNOSTICO' || estado === 'EN_REPARACION';
  });

  protected readonly formularioRepuesto = new FormGroup({
    nombre: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.maxLength(100)],
    }),
    cantidad: new FormControl(1, {
      nonNullable: true,
      validators: [Validators.required, Validators.min(1)],
    }),
    precioUnitario: new FormControl<number | null>(null, [Validators.required, Validators.min(0.01)]),
  });

  ngOnInit(): void {
    const id = Number(this.ruta.snapshot.paramMap.get('id'));
    this.ordenServicio.obtener(id).subscribe({
      next: (orden) => {
        this.orden.set(orden);
        this.cargando.set(false);
      },
      error: (err: unknown) => {
        this.errorApi.set(mensajeDeError(err));
        this.cargando.set(false);
      },
    });
  }

  protected avanzar(): void {
    const orden = this.orden();
    const nuevo = this.siguiente();
    if (!orden || !nuevo) return;
    this.enviando.set(true);
    this.errorApi.set(null);
    this.ordenServicio.cambiarEstado(orden.id, nuevo).subscribe({
      next: (actualizada) => {
        this.orden.set(actualizada);
        this.enviando.set(false);
      },
      error: (err: unknown) => {
        this.errorApi.set(mensajeDeError(err));
        this.enviando.set(false);
      },
    });
  }

  protected agregarRepuesto(): void {
    const orden = this.orden();
    if (!orden) return;
    if (this.formularioRepuesto.invalid) {
      this.formularioRepuesto.markAllAsTouched();
      return;
    }
    const valores = this.formularioRepuesto.getRawValue();
    this.enviando.set(true);
    this.errorApi.set(null);
    this.ordenServicio
      .agregarRepuesto(orden.id, {
        nombre: valores.nombre.trim(),
        cantidad: valores.cantidad,
        precioUnitario: valores.precioUnitario as number,
      })
      .subscribe({
        next: (actualizada) => {
          this.orden.set(actualizada);
          this.formularioRepuesto.reset({ nombre: '', cantidad: 1, precioUnitario: null });
          this.enviando.set(false);
        },
        error: (err: unknown) => {
          this.errorApi.set(mensajeDeError(err));
          this.enviando.set(false);
        },
      });
  }
}
