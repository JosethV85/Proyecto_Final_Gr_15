/** Formato de error que devuelve el backend (ApiError). */
export interface ApiError {
  timestamp: string;
  status: number;
  error: string;
  mensaje: string;
  detalles: string[];
}
