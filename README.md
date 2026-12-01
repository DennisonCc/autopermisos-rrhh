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

En el perfil `dev` la aplicación usa H2 en memoria y no requiere PostgreSQL.

- Aplicación: <http://localhost:8080>
- Swagger UI: <http://localhost:8080/swagger-ui.html>
- Consola H2: <http://localhost:8080/h2-console>
- Health: <http://localhost:8080/actuator/health>

Para la consola H2 use la URL JDBC `jdbc:h2:mem:autopermisos`, usuario `sa` y contraseña vacía.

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

## Endpoints

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/v1/health` | Estado del servicio |
| GET | `/actuator/health` | Health check de Spring |
| GET | `/swagger-ui.html` | Documentación interactiva de la API |

Los endpoints del módulo de permisos se documentan en Swagger a medida que se implementan.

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
