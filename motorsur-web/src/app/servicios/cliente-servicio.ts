import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from '../config';
import { Cliente, ClienteSolicitud } from '../modelos/cliente';
import { Vehiculo } from '../modelos/vehiculo';

@Injectable({ providedIn: 'root' })
export class ClienteServicio {
  private readonly http = inject(HttpClient);
  private readonly url = `${API_URL}/clientes`;

  listar(): Observable<Cliente[]> {
    return this.http.get<Cliente[]>(this.url);
  }

  crear(solicitud: ClienteSolicitud): Observable<Cliente> {
    return this.http.post<Cliente>(this.url, solicitud);
  }

  vehiculosDe(clienteId: number): Observable<Vehiculo[]> {
    return this.http.get<Vehiculo[]>(`${this.url}/${clienteId}/vehiculos`);
  }
}
