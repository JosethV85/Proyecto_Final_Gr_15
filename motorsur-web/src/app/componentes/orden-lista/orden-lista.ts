import { DatePipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ESTADOS, ETIQUETA_ESTADO, EstadoOrden, Orden, ResumenOrdenes } from '../../modelos/orden';
import { AuthServicio } from '../../servicios/auth-servicio';
import { mensajeDeError } from '../../servicios/error-http';
import { OrdenServicio } from '../../servicios/orden-servicio';
import { EstadoBadge } from '../estado-badge/estado-badge';

@Component({
  selector: 'app-orden-lista',
  imports: [RouterLink, DatePipe, EstadoBadge],
  styleUrl: './orden-lista.css',
  templateUrl: './orden-lista.html',
})
export class OrdenLista implements OnInit {
  private readonly ordenServicio = inject(OrdenServicio);
  private readonly auth = inject(AuthServicio);

  protected readonly estados = ESTADOS;
  protected readonly etiqueta = ETIQUETA_ESTADO;

  protected readonly ordenes = signal<Orden[]>([]);
  protected readonly resumen = signal<ResumenOrdenes | null>(null);
  protected readonly cargando = signal(true);
  protected readonly error = signal<string | null>(null);

  protected readonly borrador = signal(''); // lo que se escribe
  protected readonly terminoBusqueda = signal(''); // lo que se busca al hacer click en buscar
  protected readonly estadoFiltro = signal<EstadoOrden | ''>('');

  protected readonly total = computed(() => {
    const r = this.resumen();
    return r ? Object.values(r).reduce((suma, n) => suma + n, 0) : 0;
  });
  protected readonly puedeCrear = computed(() => this.auth.tieneRol('ADMIN', 'RECEPCIONISTA'));
  protected readonly esMecanico = computed(() => this.auth.tieneRol('MECANICO'));

  ngOnInit(): void {
    this.cargarResumen();
    this.cargar();
  }

  protected alEscribir(evento: Event): void {
    this.borrador.set((evento.target as HTMLInputElement).value);
  }

  protected alBuscar(): void {
    this.terminoBusqueda.set(this.borrador().trim());
    this.cargar();
  }

  protected filtrarPorEstado(estado: EstadoOrden | ''): void {
    this.estadoFiltro.set(estado);
    this.cargar();
  }

  private cargar(): void {
    this.cargando.set(true);
    this.error.set(null);
    // Un mecánico solo ve las órdenes que tiene asignadas
    const mecanicoId = this.esMecanico() ? this.auth.usuario()?.mecanicoId : null;
    this.ordenServicio
      .listar({ estado: this.estadoFiltro(), placa: this.terminoBusqueda(), mecanicoId })
      .subscribe({
        next: (lista) => {
          this.ordenes.set(lista);
          this.cargando.set(false);
        },
        error: (err: unknown) => {
          this.error.set(mensajeDeError(err).mensaje);
          this.cargando.set(false);
        },
      });
  }

  private cargarResumen(): void {
    this.ordenServicio.resumen().subscribe({
      next: (r) => this.resumen.set(r),
      error: () => this.resumen.set(null), // el error principal ya se muestra al cargar la lista
    });
  }
}
