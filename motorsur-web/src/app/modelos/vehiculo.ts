export interface Vehiculo {
  id: number;
  placa: string;
  marca: string;
  modelo: string;
  anio: number;
  clienteId: number;
  cliente: string;
}

/** Cuerpo de POST /api/vehiculos */
export interface VehiculoSolicitud {
  placa: string;
  marca: string;
  modelo: string;
  anio: number;
  clienteId: number;
}
