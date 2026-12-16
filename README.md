# Autopermisos RRHH

Sistema para la gestión y automatización de autopermisos del área de Recursos Humanos.

## Stack

- Java 21
- Spring Boot 3.4.5
- Maven Wrapper 3.9.9
- PostgreSQL 16 + Flyway
- H2 para desarrollo y pruebas
- springdoc OpenAPI / Swagger UI
- Docker / Docker Compose

## Requisitos

- JDK 21 o superior.
- Git.
- Docker y Docker Compose (solo para PostgreSQL/preproducción).
- No es necesario instalar Maven: el repositorio incluye `./mvnw`.

## Inicio rápido

```bash
git clone https://github.com/DennisonCc/autopermisos-rrhh.git
cd autopermisos-rrhh
./mvnw clean verify
./mvnw spring-boot:run
```

En Windows PowerShell puede usar `.\mvnw.cmd` en lugar de `./mvnw`.

En el perfil `dev` la aplicación usa H2 en memoria y no requiere PostgreSQL.

- Aplicación web: <http://localhost:8080>
- Swagger UI: <http://localhost:8080/swagger-ui.html>
- Consola H2: <http://localhost:8080/h2-console>
- Health: <http://localhost:8080/actuator/health>

Para la consola H2 use la URL JDBC `jdbc:h2:mem:autopermisos`, usuario `sa` y contraseña vacía.

### Usuarios de demostración

| Usuario | Contraseña | Rol |
|---|---|---|
| `analista` | `analista123` | `ANALISTA_RRHH` |
| `responsable` | `responsable123` | `RESPONSABLE_RRHH` |

## Perfiles

| Perfil | Base de datos | Esquema | Uso |
|---|---|---|---|
| `dev` | H2 en memoria | Hibernate `create-drop` | Desarrollo local |
| `test` | H2 en memoria | Hibernate `create-drop` | Pruebas automatizadas |
| `prod` | PostgreSQL 16 | Flyway + Hibernate `validate` | Preproducción y producción |

El perfil por defecto es `dev`. Para ejecutar otro perfil:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=prod
```

## Variables de entorno

| Variable | Perfil | Descripción |
|---|---|---|
| `SPRING_PROFILES_ACTIVE` | todos | Perfil activo (`dev`, `test`, `prod`) |
| `SERVER_PORT` | todos | Puerto HTTP, por defecto `8080` |
| `DB_URL` | `prod` | URL JDBC de PostgreSQL |
| `DB_USER` | `prod` | Usuario de PostgreSQL |
| `DB_PASSWORD` | `prod` | Contraseña de PostgreSQL |
| `TZ` | `prod` | Zona horaria del contenedor |

Las credenciales reales no se versionan. Se inyectan por variables de entorno o por el gestor de secretos del despliegue.

## Ejecución con Docker

```bash
docker compose up --build
```

Esto levanta PostgreSQL y la aplicación con el perfil `prod`. Flyway crea el esquema al iniciar.

## Pruebas

```bash
./mvnw clean verify
```

Las pruebas usan el perfil `test` y H2 en memoria; no necesitan PostgreSQL ni Docker.

## Flujo funcional (prototipo)

1. Iniciar sesión con un usuario de RRHH.
2. Buscar un trabajador por nombre, identificación o identificador externo.
3. Revisar la ficha consolidada (empresa, área, antigüedad y área de procedencia).
4. Preparar los formatos: el sistema valida los datos y aplica la regla configurada.
5. Revisar los tres formatos autocompletados.
6. Confirmar la emisión: se registra la fecha/hora y el usuario emisor.
7. Descargar el PDF generado.

## Endpoints

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/v1/health` | Estado del servicio |
| GET | `/api/v1/trabajadores?q=` | Busca trabajadores |
| GET | `/api/v1/trabajadores/{idExterno}` | Consulta la ficha del trabajador |
| GET | `/api/v1/permisos` | Lista los permisos registrados |
| GET | `/api/v1/permisos/{id}` | Consulta un permiso |
| POST | `/api/v1/permisos` | Crea un permiso en estado `BORRADOR` |
| POST | `/api/v1/permisos/preparar` | Prepara un permiso desde un trabajador (aplica regla y genera 3 formatos) |
| POST | `/api/v1/permisos/{id}/confirmacion` | Confirma la emisión de un permiso en revisión |
| PUT | `/api/v1/permisos/{id}` | Actualiza un permiso en estado `BORRADOR` |
| PATCH | `/api/v1/permisos/{id}/cancelar` | Cancela un permiso no emitido |
| GET | `/api/v1/permisos/{id}/pdf` | Genera el PDF de un permiso emitido |
| GET | `/actuator/health` | Health check de Spring |
| GET | `/swagger-ui.html` | Documentación interactiva de la API |

Ejemplo de preparación desde un trabajador:

```bash
curl -u analista:analista123 -X POST http://localhost:8080/api/v1/permisos/preparar \
  -H "Content-Type: application/json" \
  -d '{"trabajadorIdExterno": "T-00123"}'
```

### Reglas de negocio

- Todo permiso nuevo se crea en estado `BORRADOR`.
- Solo se puede modificar un permiso en `BORRADOR`; otro estado responde `409 Conflict`.
- Un permiso `EMITIDO` es inmutable y no se puede cancelar.
- La cancelación solo se permite desde `BORRADOR` o `EN_REVISION`.
- Las validaciones de entrada responden `400 Bad Request`; un identificador inexistente responde `404 Not Found`.
- Si falta el área de procedencia, el sistema bloquea la preparación y muestra un mensaje de validación.
- La asignación de formatos se realiza por regla (empresa actual, área de procedencia y antigüedad).

El perfil `dev` carga trabajadores, formatos y reglas de ejemplo para probar el flujo completo sin PostgreSQL.

## Estructura del repositorio

```text
autopermisos-rrhh/
├── .github/            # CI/CD, plantillas de issues, CODEOWNERS
├── docs/               # Documentación por fases del proyecto
├── src/
│   ├── main/           # Código de producción
│   └── test/           # Pruebas automatizadas
├── scripts/db/         # Scripts auxiliares de base de datos
├── docker-compose.yml
├── Dockerfile
├── mvnw / mvnw.cmd
└── pom.xml
```

## Documentación

La documentación del proyecto se organiza en `docs/`:

1. [Planificación](docs/01-planificacion/)
2. [Requisitos](docs/02-requisitos/)
3. [Diseño](docs/03-diseno/)
4. [Construcción](docs/04-construccion/)
5. [Pruebas](docs/05-pruebas/)
6. [Despliegue](docs/06-despliegue/)
7. [Mantenimiento](docs/07-mantenimiento/)
8. [Proceso del equipo](docs/proceso/)

## Contribución

Revisa [CONTRIBUTING.md](CONTRIBUTING.md) antes de enviar cambios. La rama `main` se integra únicamente mediante Pull Request revisado.

## Licencia

Este proyecto se distribuye bajo la licencia MIT. Consulta [LICENSE](LICENSE).
