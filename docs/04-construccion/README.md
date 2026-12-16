# Construcción

En esta fase se documenta la implementación del sistema.

## Módulo de permisos

El primer módulo implementado es la gestión de solicitudes de permiso laboral con una arquitectura en capas.

```text
com.autopermisos.rrhh
├── config/          OpenAPI y datos de ejemplo del perfil dev
├── controller/      HealthController y PermisoController
├── domain/          Permiso y EstadoPermiso
├── dto/             PermisoRequest y PermisoResponse
├── exception/       Manejo uniforme de errores HTTP
├── repository/      PermisoRepository (Spring Data JPA)
└── service/         Reglas de negocio de los permisos
```

### Entidad `Permiso`

| Campo | Tipo | Regla |
|---|---|---|
| `id` | Long | Generado por la base de datos |
| `trabajadorIdExterno` | String(50) | Obligatorio |
| `nombreTrabajador` | String(150) | Obligatorio |
| `empresaActualCodigo` | String(20) | Obligatorio |
| `areaActualCodigo` | String(20) | Obligatorio |
| `fechaIngreso` | LocalDate | Obligatoria, no futura |
| `areaProcedenciaCodigo` | String(20) | Opcional |
| `estado` | `EstadoPermiso` | `BORRADOR`, `EN_REVISION`, `EMITIDO`, `CANCELADO` |
| `fechaCreacion` | Instant | Generada al persistir |
| `fechaHoraEmision` | Instant | Se completa al emitir |
| `version` | Long | Bloqueo optimista |

### Capas

- **Controller:** expone `/api/v1/permisos`, valida el cuerpo con Bean Validation y responde los códigos HTTP.
- **Service:** aplica las reglas de estado y la normalización de textos; es transaccional.
- **Repository:** acceso a datos mediante Spring Data JPA. La consulta derivada `findByEstado(EstadoPermiso, Sort)` permite filtrar el listado por estado, conservando el orden por id.
- **DTO:** separa el contrato HTTP de la entidad; el estado no se recibe desde el cliente.
- **Exception:** convierte errores de validación, parámetros inválidos, recursos inexistentes y conflictos en respuestas `ProblemDetail` con tipo `application/problem+json`.

### Contrato HTTP

- `POST /api/v1/permisos` devuelve `201 Created` y el encabezado `Location` con la ruta del recurso creado.
- `GET /api/v1/permisos?estado=BORRADOR` utiliza el filtro opcional; sin parámetro lista todos los permisos.
- Los DTO de entrada incluyen ejemplos de datos válidos para ejecutar las operaciones desde Swagger UI.

### Respuestas de error

```json
{
  "type": "about:blank",
  "title": "Bad Request",
  "status": 400,
  "detail": "La solicitud contiene datos inválidos",
  "instance": "/api/v1/permisos",
  "timestamp": "2026-12-15T05:00:00Z",
  "detalles": {
    "nombreTrabajador": "El nombre del trabajador es obligatorio"
  }
}
```

### Compilación

```bash
./mvnw clean verify
./mvnw spring-boot:run
```

El perfil `dev` usa H2 y carga tres permisos de ejemplo. El perfil `prod` usa PostgreSQL, Flyway y `ddl-auto=validate`.
