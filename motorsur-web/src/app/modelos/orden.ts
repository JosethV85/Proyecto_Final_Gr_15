export type EstadoOrden = 'PENDIENTE' | 'EN_DIAGNOSTICO' | 'EN_REPARACION' | 'TERMINADO' | 'ENTREGADO';

/** Los estados en el orden en que se avanzan. */
export const ESTADOS: EstadoOrden[] = [
  'PENDIENTE',
  'EN_DIAGNOSTICO',
  'EN_REPARACION',
  'TERMINADO',
  'ENTREGADO',
];

export const ETIQUETA_ESTADO: Record<EstadoOrden, string> = {
  PENDIENTE: 'Pendiente',
  EN_DIAGNOSTICO: 'En diagnóstico',
  EN_REPARACION: 'En reparación',
  TERMINADO: 'Terminado',
  ENTREGADO: 'Entregado',
};

export interface Repuesto {
  id: number;
  nombre: string;
  cantidad: number;
  precioUnitario: number;
  subtotal: number;
}

export interface Orden {
  id: number;
  codigo: string;
  vehiculoId: number;
  placa: string;
  cliente: string;
  mecanicoId: number;
  mecanico: string;
  descripcion: string;
  fechaIngreso: string;
  fechaEstimadaEntrega: string;
  estado: EstadoOrden;
  repuestos: Repuesto[];
  totalRepuestos: number;
}

/** Cuerpo de POST /api/ordenes */
export interface OrdenSolicitud {
  vehiculoId: number;
  mecanicoId: number;
  fechaEstimadaEntrega: string;
  descripcion: string;
}

/** Cuerpo de POST /api/ordenes/{id}/repuestos */
export interface RepuestoSolicitud {
  nombre: string;
  cantidad: number;
  precioUnitario: number;
}

/** Respuesta de GET /api/ordenes/resumen */
export type ResumenOrdenes = Record<EstadoOrden, number>;
