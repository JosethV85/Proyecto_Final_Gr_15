export interface Cliente {
  id: number;
  nombres: string;
  dni: string;
  telefono: string;
  correo: string | null;
}

/** Cuerpo de POST /api/clientes */
export interface ClienteSolicitud {
  nombres: string;
  dni: string;
  telefono: string;
  correo: string | null;
}
