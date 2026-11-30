import { Routes } from '@angular/router';
import { authGuard } from './auth/auth-guard';
import { ClienteLista } from './componentes/cliente-lista/cliente-lista';
import { Login } from './componentes/login/login';
import { OrdenDetalle } from './componentes/orden-detalle/orden-detalle';
import { OrdenForm } from './componentes/orden-form/orden-form';
import { OrdenLista } from './componentes/orden-lista/orden-lista';
import { VehiculoHistorial } from './componentes/vehiculo-historial/vehiculo-historial';

export const routes: Routes = [
  { path: 'login', component: Login, title: 'Iniciar sesión · MotorSur' },
  { path: 'ordenes', component: OrdenLista, canActivate: [authGuard], title: 'Órdenes · MotorSur' },
  // "nueva" va antes que ":id" para que no se confunda con un identificador
  { path: 'ordenes/nueva', component: OrdenForm, canActivate: [authGuard], title: 'Nueva orden · MotorSur' },
  { path: 'ordenes/:id', component: OrdenDetalle, canActivate: [authGuard], title: 'Detalle de la orden · MotorSur' },
  { path: 'clientes', component: ClienteLista, canActivate: [authGuard], title: 'Clientes y vehículos · MotorSur' },
  { path: 'vehiculos/:id/historial', component: VehiculoHistorial, canActivate: [authGuard], title: 'Historial del vehículo · MotorSur' },
  { path: '', pathMatch: 'full', redirectTo: 'ordenes' },
  { path: '**', redirectTo: 'ordenes' },
];
