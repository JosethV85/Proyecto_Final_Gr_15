import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from '../config';
import { Mecanico } from '../modelos/mecanico';

@Injectable({ providedIn: 'root' })
export class MecanicoServicio {
  private readonly http = inject(HttpClient);

  listar(): Observable<Mecanico[]> {
    return this.http.get<Mecanico[]>(`${API_URL}/mecanicos`);
  }
}
