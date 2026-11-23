export type Rol = 'ADMIN' | 'RECEPCIONISTA' | 'MECANICO';

export interface Usuario {
  id: number;
  nombre: string;
  email: string;
  rol: Rol;
  mecanicoId: number | null;
}

/** Respuesta de POST /api/auth/login (también es lo que guardamos como sesión). */
export interface LoginRespuesta {
  token: string;
  usuario: Usuario;
}
