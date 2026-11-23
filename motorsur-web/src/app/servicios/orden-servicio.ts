import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from '../config';
import {
  EstadoOrden,
  Orden,
  OrdenSolicitud,
  RepuestoSolicitud,
  ResumenOrdenes,
} from '../modelos/orden';

export interface FiltrosOrden {
  estado?: EstadoOrden | '';
  placa?: string;
  mecanicoId?: number | null;
}

@Injectable({ providedIn: 'root' })
export class OrdenServicio {
  private readonly http = inject(HttpClient);
  private readonly url = `${API_URL}/ordenes`;

  listar(filtros: FiltrosOrden = {}): Observable<Orden[]> {
    let params = new HttpParams();
    if (filtros.estado) params = params.set('estado', filtros.estado);
    if (filtros.placa) params = params.set('placa', filtros.placa);
    if (filtros.mecanicoId) params = params.set('mecanicoId', filtros.mecanicoId);
    return this.http.get<Orden[]>(this.url, { params });
  }

  resumen(): Observable<ResumenOrdenes> {
    return this.http.get<ResumenOrdenes>(`${this.url}/resumen`);
  }

  obtener(id: number): Observable<Orden> {
    return this.http.get<Orden>(`${this.url}/${id}`);
  }

  crear(solicitud: OrdenSolicitud): Observable<Orden> {
    return this.http.post<Orden>(this.url, solicitud);
  }

  cambiarEstado(id: number, estado: EstadoOrden): Observable<Orden> {
    return this.http.patch<Orden>(`${this.url}/${id}/estado`, { estado });
  }

  agregarRepuesto(id: number, solicitud: RepuestoSolicitud): Observable<Orden> {
    return this.http.post<Orden>(`${this.url}/${id}/repuestos`, solicitud);
  }
}
