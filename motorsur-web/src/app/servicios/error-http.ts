import { HttpErrorResponse } from '@angular/common/http';
import { ApiError } from '../modelos/api-error';

export interface ErrorVisible {
  mensaje: string;
  detalles: string[];
}

/** Convierte cualquier error HTTP en un mensaje que se pueda mostrar al usuario. */
export function mensajeDeError(err: unknown): ErrorVisible {
  if (err instanceof HttpErrorResponse) {
    if (err.status === 0) {
      return {
        mensaje: 'No se pudo conectar con el servidor. ¿Está encendido el backend (Tomcat)?',
        detalles: [],
      };
    }
    const cuerpo = err.error as Partial<ApiError> | null;
    if (cuerpo && typeof cuerpo === 'object' && cuerpo.mensaje) {
      return { mensaje: cuerpo.mensaje, detalles: cuerpo.detalles ?? [] };
    }
    return { mensaje: `Error ${err.status}: ${err.statusText}`, detalles: [] };
  }
  return { mensaje: 'Ocurrió un error inesperado', detalles: [] };
}
