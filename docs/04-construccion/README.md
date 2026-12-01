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
- **Repository:** acceso a datos mediante Spring Data JPA.
- **DTO:** separa el contrato HTTP de la entidad; el estado no se recibe desde el cliente.
- **Exception:** convierte errores de validación, recursos inexistentes y conflictos en respuestas JSON uniformes.

### Respuestas de error

```json
{
  "timestamp": "2026-12-01T22:30:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "La solicitud contiene datos inválidos",
  "path": "/api/v1/permisos",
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
