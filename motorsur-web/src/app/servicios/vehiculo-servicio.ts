import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from '../config';
import { Orden } from '../modelos/orden';
import { Vehiculo, VehiculoSolicitud } from '../modelos/vehiculo';

@Injectable({ providedIn: 'root' })
export class VehiculoServicio {
  private readonly http = inject(HttpClient);
  private readonly url = `${API_URL}/vehiculos`;

  listar(placa = ''): Observable<Vehiculo[]> {
    let params = new HttpParams();
    if (placa) params = params.set('placa', placa);
    return this.http.get<Vehiculo[]>(this.url, { params });
  }

  obtener(id: number): Observable<Vehiculo> {
    return this.http.get<Vehiculo>(`${this.url}/${id}`);
  }

  /** Todas las órdenes de servicio del vehículo, de la más reciente a la más antigua. */
  historial(id: number): Observable<Orden[]> {
    return this.http.get<Orden[]>(`${this.url}/${id}/ordenes`);
  }

  crear(solicitud: VehiculoSolicitud): Observable<Vehiculo> {
    return this.http.post<Vehiculo>(this.url, solicitud);
  }
}
