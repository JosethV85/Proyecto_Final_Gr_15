import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { AbstractControl, FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Cliente } from '../../modelos/cliente';
import { Vehiculo } from '../../modelos/vehiculo';
import { AuthServicio } from '../../servicios/auth-servicio';
import { ClienteServicio } from '../../servicios/cliente-servicio';
import { ErrorVisible, mensajeDeError } from '../../servicios/error-http';
import { VehiculoServicio } from '../../servicios/vehiculo-servicio';

const ANIO_ACTUAL = new Date().getFullYear();

@Component({
  selector: 'app-cliente-lista',
  imports: [ReactiveFormsModule, RouterLink],
  styleUrl: './cliente-lista.css',
  templateUrl: './cliente-lista.html',
})
export class ClienteLista implements OnInit {
  private readonly clienteServicio = inject(ClienteServicio);
  private readonly vehiculoServicio = inject(VehiculoServicio);
  private readonly auth = inject(AuthServicio);

  protected readonly anioActual = ANIO_ACTUAL;

  protected readonly clientes = signal<Cliente[]>([]);
  protected readonly vehiculos = signal<Vehiculo[]>([]);
  protected readonly cargando = signal(true);
  protected readonly errorLista = signal<string | null>(null);
  protected readonly errorForm = signal<ErrorVisible | null>(null);
  protected readonly exito = signal<string | null>(null);
  protected readonly enviando = signal(false);

  protected readonly borrador = signal(''); // lo que se escribe
  protected readonly terminoBusqueda = signal(''); // lo que se busca al hacer click en buscar

  protected readonly mostrarFormCliente = signal(false);
  /** Id del cliente al que se le está agregando un vehículo (null si ninguno). */
  protected readonly clienteConFormVehiculo = signal<number | null>(null);

  protected readonly puedeRegistrar = computed(() => this.auth.tieneRol('ADMIN', 'RECEPCIONISTA'));

  /** Vehículos agrupados por cliente. */
  private readonly vehiculosPorCliente = computed(() => {
    const mapa = new Map<number, Vehiculo[]>();
    for (const v of this.vehiculos()) {
      const lista = mapa.get(v.clienteId) ?? [];
      lista.push(v);
      mapa.set(v.clienteId, lista);
    }
    return mapa;
  });

  /** Clientes ordenados por nombre y filtrados por nombre, DNI o placa de alguno de sus vehículos. */
  protected readonly clientesVisibles = computed(() => {
    const texto = this.terminoBusqueda().toLowerCase();
    return [...this.clientes()]
      .sort((a, b) => a.nombres.localeCompare(b.nombres))
      .filter(
        (c) =>
          !texto ||
          c.nombres.toLowerCase().includes(texto) ||
          c.dni.includes(texto) ||
          this.vehiculosDe(c.id).some((v) => v.placa.toLowerCase().includes(texto)),
      );
  });

  protected readonly formCliente = new FormGroup({
    nombres: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.minLength(3), Validators.maxLength(120)],
    }),
    dni: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.pattern(/^\d{8}$/)],
    }),
    telefono: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.pattern(/^9\d{8}$/)],
    }),
    correo: new FormControl('', { nonNullable: true, validators: [Validators.email] }),
  });

  protected readonly formVehiculo = new FormGroup({
    placa: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.pattern(/^[A-Za-z0-9]{3}-\d{3}$/)],
    }),
    marca: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.minLength(2), Validators.maxLength(50)],
    }),
    modelo: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.minLength(2), Validators.maxLength(50)],
    }),
    anio: new FormControl<number | null>(null, [
      Validators.required,
      Validators.min(1990),
      Validators.max(ANIO_ACTUAL),
    ]),
  });

  ngOnInit(): void {
    this.cargar();
  }

  protected vehiculosDe(clienteId: number): Vehiculo[] {
    return this.vehiculosPorCliente().get(clienteId) ?? [];
  }

  /** ¿El control tiene un error que ya se puede mostrar? */
  protected invalido(control: AbstractControl): boolean {
    return control.invalid && (control.touched || control.dirty);
  }

  protected alEscribir(evento: Event): void {
    this.borrador.set((evento.target as HTMLInputElement).value);
  }

  protected alBuscar(): void {
    this.terminoBusqueda.set(this.borrador().trim());
  }

  protected alternarFormCliente(): void {
    this.mostrarFormCliente.update((abierto) => !abierto);
    this.clienteConFormVehiculo.set(null);
    this.formCliente.reset();
    this.errorForm.set(null);
  }

  protected alternarFormVehiculo(clienteId: number): void {
    this.mostrarFormCliente.set(false);
    this.clienteConFormVehiculo.set(this.clienteConFormVehiculo() === clienteId ? null : clienteId);
    this.formVehiculo.reset();
    this.errorForm.set(null);
  }

  protected guardarCliente(): void {
    if (this.formCliente.invalid) {
      this.formCliente.markAllAsTouched();
      return;
    }
    const v = this.formCliente.getRawValue();
    this.enviando.set(true);
    this.errorForm.set(null);
    this.exito.set(null);
    this.clienteServicio
      .crear({
        nombres: v.nombres.trim(),
        dni: v.dni,
        telefono: v.telefono,
        correo: v.correo.trim() === '' ? null : v.correo.trim(),
      })
      .subscribe({
        next: (cliente) => {
          this.clientes.update((lista) => [...lista, cliente]);
          this.formCliente.reset();
          this.mostrarFormCliente.set(false);
          this.exito.set(`Cliente «${cliente.nombres}» registrado. Ahora puedes agregarle un vehículo.`);
          this.enviando.set(false);
        },
        error: (err: unknown) => {
          this.errorForm.set(mensajeDeError(err));
          this.enviando.set(false);
        },
      });
  }

  protected guardarVehiculo(cliente: Cliente): void {
    if (this.formVehiculo.invalid) {
      this.formVehiculo.markAllAsTouched();
      return;
    }
    const v = this.formVehiculo.getRawValue();
    this.enviando.set(true);
    this.errorForm.set(null);
    this.exito.set(null);
    this.vehiculoServicio
      .crear({
        placa: v.placa.toUpperCase(),
        marca: v.marca.trim(),
        modelo: v.modelo.trim(),
        anio: v.anio as number,
        clienteId: cliente.id,
      })
      .subscribe({
        next: (vehiculo) => {
          this.vehiculos.update((lista) => [...lista, vehiculo]);
          this.formVehiculo.reset();
          this.clienteConFormVehiculo.set(null);
          this.exito.set(`Vehículo ${vehiculo.placa} registrado para ${cliente.nombres}.`);
          this.enviando.set(false);
        },
        error: (err: unknown) => {
          this.errorForm.set(mensajeDeError(err));
          this.enviando.set(false);
        },
      });
  }

  private cargar(): void {
    this.cargando.set(true);
    this.errorLista.set(null);
    this.clienteServicio.listar().subscribe({
      next: (lista) => {
        this.clientes.set(lista);
        this.cargando.set(false);
      },
      error: (err: unknown) => {
        this.errorLista.set(mensajeDeError(err).mensaje);
        this.cargando.set(false);
      },
    });
    this.vehiculoServicio.listar().subscribe({
      next: (lista) => this.vehiculos.set(lista),
      error: (err: unknown) => this.errorLista.set(mensajeDeError(err).mensaje),
    });
  }
}
