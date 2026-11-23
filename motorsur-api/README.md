# MotorSur API (backend)

API REST del proyecto **MotorSur Web** (órdenes de servicio de un taller mecánico), hecha para el curso
**Soluciones Web y Aplicaciones Distribuidas** siguiendo el mismo esquema del proyecto BiblioCampus del docente:
Spring Boot + JPA + **H2 en archivo** + consola H2, clases con sufijos en español (`Controlador`, `Servicio`,
`Repositorio`) y seguridad "de mentira" con `SesionFalsa`. Se empaqueta como **WAR** para **Apache Tomcat 10.1**.

## Requisitos
- JDK 17 o superior (21 también sirve).
- Apache Tomcat 10.1 (Spring Boot 3 usa `jakarta.*`, por eso NO sirve Tomcat 9).
- VS Code con la extensión **Community Server Connectors** (o cualquier forma de desplegar un WAR en Tomcat).
- No necesitas instalar Maven: el proyecto trae el **Maven Wrapper** (`mvnw` / `mvnw.cmd`).
- Postman para las pruebas.

## Opción A: desplegar el WAR en Tomcat (como en clase)
1. Genera el WAR:
   ```bash
   # macOS / Linux
   ./mvnw clean package
   # Windows
   mvnw.cmd clean package
   ```
   Queda en `target/motorsur-api.war`.
2. En VS Code, en la vista **Servers** (Community Server Connectors), crea o agrega el servidor **Apache Tomcat 10.1**.
3. Clic derecho sobre el servidor → **Add Deployment** → elige `target/motorsur-api.war`.
4. **Start Server**. Si el WAR no se publica solo, clic derecho sobre el servidor → **Publish Server (Full)**.
5. Comprueba en el navegador: <http://localhost:8080/motorsur-api/api/mecanicos>

La API queda en **http://localhost:8080/motorsur-api/api** (el nombre del WAR define el contexto `/motorsur-api`).
Cada vez que cambies código: `./mvnw clean package` y vuelve a publicar.

## Opción B: sin Tomcat (para probar rápido)
```bash
./mvnw spring-boot:run
```
Queda en **http://localhost:8081/motorsur-api/api** (puerto 8081 para no chocar con el Tomcat del 8080).

## Consola H2
- Con Tomcat: <http://localhost:8080/motorsur-api/h2-console> — con `spring-boot:run`: <http://localhost:8081/motorsur-api/h2-console>
- **JDBC URL:** `jdbc:h2:file:./data/motorsur` · **User:** `sa` · **Password:** (vacío)
- Consultas de prueba (en H2 2.x `SHOW COLUMNS` lleva `FROM`):
  ```sql
  SHOW COLUMNS FROM CLIENTES;
  SELECT * FROM ORDENES_SERVICIO;
  ```
- La ruta `./data` es relativa a la carpeta desde donde corre el servidor. Si en Tomcat la consola aparece vacía,
  busca el archivo `data/motorsur.mv.db` o usa una ruta absoluta en `spring.datasource.url`
  (por ejemplo `jdbc:h2:file:C:/motorsur/data/motorsur`).
- Para empezar de cero, apaga el servidor y borra la carpeta `data/`: se recrea con los datos de prueba.

## Datos de prueba
Al primer arranque `DatosPrueba` carga 3 mecánicos, 2 clientes, 3 vehículos y 3 órdenes (todo ficticio).
Usuarios de prueba (clave `1234`):

| Correo | Rol |
|---|---|
| `admin@motorsur.pe` | ADMIN (gerente) |
| `recepcion@motorsur.pe` | RECEPCIONISTA |
| `mecanico@motorsur.pe` | MECANICO (Carlos Mendoza, mecánico 1) |

## Endpoints
| Método | Ruta | Descripción | Quién |
|---|---|---|---|
| POST | `/api/auth/login` | `{"email","password"}` → `{"token","usuario"}` (401 si es incorrecto) | Público |
| GET | `/api/clientes` · `/api/clientes/{id}` · `/api/clientes/{id}/vehiculos` | Consultas de clientes | Cualquier sesión |
| POST · PUT | `/api/clientes` · `/api/clientes/{id}` | Registrar / actualizar cliente | ADMIN, RECEPCIONISTA |
| DELETE | `/api/clientes/{id}` | Eliminar (409 si tiene vehículos) | ADMIN |
| GET | `/api/vehiculos?placa=` · `/api/vehiculos/{id}` · `/api/vehiculos/{id}/ordenes` | Consultas e historial | Cualquier sesión |
| POST · PUT | `/api/vehiculos` · `/api/vehiculos/{id}` | Registrar / actualizar vehículo | ADMIN, RECEPCIONISTA |
| GET | `/api/mecanicos` | Mecánicos activos | Cualquier sesión |
| GET | `/api/ordenes?estado=&placa=&mecanicoId=` | Lista con filtros opcionales | Cualquier sesión |
| GET | `/api/ordenes/resumen` | Cantidad de órdenes por estado | Cualquier sesión |
| GET | `/api/ordenes/{id}` | Detalle (404 si no existe) | Cualquier sesión |
| POST | `/api/ordenes` | Crear orden (409 si el vehículo ya tiene una abierta) | ADMIN, RECEPCIONISTA |
| PATCH | `/api/ordenes/{id}/estado` | `{"estado":"EN_DIAGNOSTICO"}` (solo al estado siguiente) | Cualquier sesión |
| POST | `/api/ordenes/{id}/repuestos` | Registrar repuesto (solo en diagnóstico o reparación) | Cualquier sesión |

Estados de una orden, en orden: `PENDIENTE → EN_DIAGNOSTICO → EN_REPARACION → TERMINADO → ENTREGADO`.

## Modo con / sin token
En `application.properties`:
```properties
motorsur.exigir-token=false   # sin token, las peticiones anónimas actúan como ADMIN (útil con Postman)
motorsur.exigir-token=true    # la API responde 401 sin "Authorization: Bearer <token>" y 403 si el rol no alcanza
```
Si la petición trae token, siempre se respeta su rol. Reinicia el servidor después de cambiar el valor.

## Pruebas con Postman
1. Importa `postman/MotorSur-API.postman_collection.json`.
2. Con el servidor corriendo, abre el **Runner** y ejecuta la colección completa (26 casos, en orden).
3. Si usas la Opción B, cambia la variable `baseUrl` a `http://localhost:8081/motorsur-api/api`.

## Aviso de seguridad
El "token" es solo `Base64("idUsuario:ROL")`, **sin firma**, y las contraseñas están en texto plano.
Es únicamente para practicar el flujo con Angular. En un sistema real se usa Spring Security + JWT firmado
y contraseñas con BCrypt.

## Estructura
```
src/main/java/pe/edu/upn/motorsur/
├── MotorsurApplication.java   (extiende SpringBootServletInitializer para el WAR)
├── model/        Cliente, Vehiculo, Mecanico, Orden, DetalleRepuesto, Usuario, EstadoOrden, Rol   (@Entity)
├── dto/          *Request (entrada, con validaciones) y *Response (salida)
├── repository/   *Repositorio (Spring Data JPA)
├── service/      *Servicio (reglas de negocio, @Transactional)
├── controller/   *Controlador (@RestController, @CrossOrigin para Angular en :4200)
├── seguridad/    SesionFalsa
├── mapper/       Mapeador (entidad -> DTO)
├── exception/    GlobalExceptionHandler, ApiError (errores con formato único)
└── config/       DatosPrueba (CommandLineRunner)
```

### Arquitectura en capas (N-tier)
```
Cliente (Angular)  --HTTP/JSON-->  controller  -->  service  -->  repository  -->  H2
                                   Presentación     Negocio       Datos
```
Cada capa solo llama a la de abajo: el controlador **nunca** llama directo al repositorio.

## Formato de errores
```json
{
  "timestamp": "2026-11-22T10:15:30",
  "status": 409,
  "error": "Conflict",
  "mensaje": "El vehículo ABC-123 ya tiene una orden de servicio abierta",
  "detalles": []
}
```
En errores de validación (400), `detalles` trae un texto por campo: `"dni: El DNI debe tener exactamente 8 dígitos"`.
