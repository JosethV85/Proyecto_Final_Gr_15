# MotorSur Web (frontend)

Aplicación **Angular 21** del proyecto MotorSur Web (gestión de órdenes de servicio de un taller mecánico),
curso *Soluciones Web y Aplicaciones Distribuidas*. Misma organización que BiblioCampus: componentes standalone,
signals, Bootstrap 5.3 instalado con npm y la URL de la API en un solo lugar (`API_URL`).

Consume la API REST del proyecto **motorsur-api** (Spring Boot en Tomcat).

## Requisitos
- Node.js (LTS compatible con Angular 21: 20.19+, 22.12+ o 24) y npm.
- El backend `motorsur-api` corriendo (ver su README).

## Cómo ejecutarlo
```bash
npm install        # instala Angular y Bootstrap (npm install bootstrap)
npm start          # = ng serve  ->  http://localhost:4200
```

### Conectar con el backend
La URL de la API está en `src/app/config.ts`:
```ts
export const API_URL = 'http://localhost:8080/motorsur-api/api';   // backend en Tomcat
// export const API_URL = 'http://localhost:8081/motorsur-api/api'; // backend con ./mvnw spring-boot:run
```
El backend solo acepta peticiones del origen `http://localhost:4200` (CORS), así que abre la app en esa dirección.

### Cuentas de prueba (clave `1234`)
| Correo | Rol | Qué puede hacer |
|---|---|---|
| `recepcion@motorsur.pe` | RECEPCIONISTA | Ver órdenes, crear órdenes, cambiar estados, registrar repuestos |
| `mecanico@motorsur.pe` | MECANICO | Ver solo sus órdenes, cambiar estados, registrar repuestos |
| `admin@motorsur.pe` | ADMIN | Todo |

## Pantallas de este avance
| Ruta | Componente | Descripción |
|---|---|---|
| `/login` | `Login` | Inicio de sesión (formulario reactivo con validaciones) |
| `/ordenes` | `OrdenLista` | Panel con resumen por estado, búsqueda por placa y tabla de órdenes |
| `/ordenes/nueva` | `OrdenForm` | Registro de una orden: cliente → vehículos del cliente, mecánico, fecha y descripción |
| `/ordenes/:id` | `OrdenDetalle` | Detalle, botón para avanzar de estado y registro de repuestos con su total |
| `/vehiculos/:id/historial` | `VehiculoHistorial` | Historial de servicios de un vehículo: todas sus órdenes, total en repuestos y orden abierta (se entra desde «Clientes» o desde el detalle de una orden) |
| `/clientes` | `ClienteLista` | Clientes con sus vehículos, búsqueda por nombre, DNI o placa, y registro de clientes y vehículos (ADMIN y RECEPCIONISTA) |

Las rutas internas están protegidas con `authGuard`: sin sesión se vuelve a `/login`.

## Estructura
```
src/app/
├── app.ts · app.html · app.config.ts · app.routes.ts
├── config.ts                 API_URL
├── auth/                     auth-guard.ts, auth-interceptor.ts (agrega "Authorization: Bearer <token>")
├── modelos/                  orden, cliente, vehiculo, mecanico, usuario, api-error  (interfaces TypeScript)
├── servicios/                auth-servicio, orden-servicio, cliente-servicio, vehiculo-servicio, mecanico-servicio, error-http
└── componentes/              navbar, login, estado-badge, orden-lista, orden-form, orden-detalle, cliente-lista, vehiculo-historial
```

Cada componente llama a un **servicio**, y el servicio es el único que usa `HttpClient`.
Los errores del backend (`{ mensaje, detalles }`) se muestran con `mensajeDeError()`.

## Bootstrap con npm
Bootstrap se instaló con `npm install bootstrap` y se registra en `angular.json`:
```json
"styles": [
  "node_modules/bootstrap/dist/css/bootstrap.min.css",
  "src/styles.css"
]
```
`src/styles.css` contiene el tema de MotorSur (colores, botones, etiquetas de estado) sobre Bootstrap.

## Compilar
```bash
npm run build      # = ng build  ->  dist/motorsur-web
```
(El build de producción descarga las tipografías de Google Fonts, así que necesita internet.)
