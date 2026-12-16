# Changelog

Todos los cambios relevantes de este proyecto se documentan en este archivo.

El formato está basado en [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/)
y este proyecto sigue [Semantic Versioning](https://semver.org/lang/es/).

## [Unreleased]

### Added

- Integración del taller: Location, filtro por estado y errores ProblemDetail.
- Inicio con indicadores y pantallas web de creación, edición, consulta y cancelación de borradores.
- PostgreSQL local persistente, migración de usuarios con BCrypt y scripts de arranque/pruebas.
- Pruebas unitarias, funcionales, seguridad, caída de fuente, PostgreSQL y carga de cinco usuarios.
- Cobertura JaCoCo y documentación reproducible de la estrategia de pruebas.
- Primera versión web con acceso de RRHH, búsqueda y ficha laboral con Thymeleaf.
- Fuente corporativa simulada de 12 trabajadores y cuatro empresas en desarrollo.
- Validación de datos faltantes y antigüedad desde el ingreso original.
- Autenticación por sesión, autorización por rol y protección CSRF.
- Pruebas web y de antigüedad, y guion de presentación de la primera versión.
- Estructura inicial del repositorio.
- Configuración base de Spring Boot con Maven.
- Maven Wrapper 3.9.9 para compilar sin Maven instalado.
- Perfiles `dev`, `test` y `prod` con H2 y PostgreSQL.
- Migraciones Flyway y documentación OpenAPI con Swagger UI.
- CRUD de permisos con validaciones y regla de estados.
- Manejo uniforme de errores `400`, `404` y `409`.
- Datos de ejemplo del perfil `dev` y pruebas de integración.
- Pipeline de integración continua.
- Plantillas de issues y Pull Requests.
- Orquestación con Docker Compose.
- Documentación inicial por fases.
- Hoja de decisiones y documentación de entornos.

## [0.1.0] - 2026-11-15

### Added

- Primera versión del esqueleto del proyecto.
