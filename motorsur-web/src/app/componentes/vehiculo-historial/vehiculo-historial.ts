import { CurrencyPipe, DatePipe, Location } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { Orden } from '../../modelos/orden';
import { Vehiculo } from '../../modelos/vehiculo';
import { mensajeDeError } from '../../servicios/error-http';
import { VehiculoServicio } from '../../servicios/vehiculo-servicio';
import { EstadoBadge } from '../estado-badge/estado-badge';

/** Historial de servicios de un vehículo: todas sus órdenes, de la más reciente a la más antigua. */
@Component({
  selector: 'app-vehiculo-historial',
  imports: [RouterLink, DatePipe, CurrencyPipe, EstadoBadge],
  styleUrl: './vehiculo-historial.css',
  templateUrl: './vehiculo-historial.html',
})
export class VehiculoHistorial implements OnInit {
  private readonly ruta = inject(ActivatedRoute);
  private readonly location = inject(Location);
  private readonly vehiculoServicio = inject(VehiculoServicio);

  protected readonly vehiculo = signal<Vehiculo | null>(null);
  protected readonly ordenes = signal<Orden[]>([]);
  protected readonly cargando = signal(true);
  protected readonly error = signal<string | null>(null);

  /** Total gastado en repuestos en todas las órdenes del vehículo. */
  protected readonly totalRepuestos = computed(() =>
    this.ordenes().reduce((suma, o) => suma + o.totalRepuestos, 0),
  );

  /** La orden que todavía no se entrega, si existe. */
  protected readonly ordenAbierta = computed(() => this.ordenes().find((o) => o.estado !== 'ENTREGADO') ?? null);

  ngOnInit(): void {
    const id = Number(this.ruta.snapshot.paramMap.get('id'));
    forkJoin({
      vehiculo: this.vehiculoServicio.obtener(id),
      ordenes: this.vehiculoServicio.historial(id),
    }).subscribe({
      next: ({ vehiculo, ordenes }) => {
        this.vehiculo.set(vehiculo);
        this.ordenes.set(ordenes);
        this.cargando.set(false);
      },
      error: (err: unknown) => {
        this.error.set(mensajeDeError(err).mensaje);
        this.cargando.set(false);
      },
    });
  }

  protected volver(): void {
    this.location.back();
  }
}
