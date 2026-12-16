# Entornos de Autopermisos RRHH

## Resumen

| Entorno | Perfil | Base de datos | Cómo se ejecuta | Responsable |
|---|---|---|---|---|
| Local | `local` | PostgreSQL 16 persistente | `./scripts/iniciar-local.ps1` | Cada integrante |
| Desarrollo alternativo | `dev` | H2 en memoria | `./mvnw spring-boot:run -Dspring-boot.run.profiles=dev` | Cada integrante |
| Pruebas | `test` | H2 en memoria | `./mvnw clean verify` | Integrante de calidad |
| Preproducción | `prod` con Docker Compose | PostgreSQL 16 en contenedor | `docker compose up --build` | Dennison / DevOps |
| Producción | `prod` | PostgreSQL 16 administrado | Pipeline de GitHub Actions y contenedor con TLS | Dennison / DevOps |

La preproducción y la producción usan el mismo perfil `prod`; cambian la infraestructura, las credenciales y la configuración de despliegue. La producción se habilitará en la Unidad 2, cuando exista el pipeline de despliegue. Hasta entonces, la preproducción se valida con Docker Compose.

## Requisitos de la máquina local

- JDK 21 o superior.
- Git configurado con nombre y correo reales.
- IDE: IntelliJ IDEA, VS Code o Eclipse con soporte Maven.
- Maven Wrapper incluido en el repositorio (`./mvnw`); no es necesario instalar Maven.
- Docker y Docker Compose para probar PostgreSQL en preproducción.
- Codificación UTF-8 y fin de línea LF (ver `.editorconfig`).

## Variables de entorno (solo nombres, nunca valores)

| Variable | Entornos | Para qué |
|---|---|---|
| `SPRING_PROFILES_ACTIVE` | preprod, prod | Selecciona el perfil `prod` |
| `DB_URL` | preprod, prod | URL JDBC de PostgreSQL |
| `DB_USER` | preprod, prod | Usuario de la base de datos |
| `DB_PASSWORD` | preprod, prod | Contraseña de la base de datos |
| `RRHH_USER` / `RRHH_PASSWORD` | local, preprod, prod | Aprovisionamiento inicial del usuario de RRHH |
| `DB_TEST_URL` | pruebas PostgreSQL | Base independiente de pruebas |
| `SERVER_PORT` | local, preprod, prod | Puerto HTTP de la aplicación |
| `TZ` | preprod, prod | Zona horaria del contenedor |
| `JAVA_OPTS` | preprod, prod | Opciones de memoria de la JVM |

Las credenciales reales se pasan por variables de entorno, `docker compose` o el gestor de secretos del despliegue. Nunca se escriben en `application-*.properties`, en el `README` ni en el repositorio.

## Configuración de Git e IDE

Cada integrante debe verificar:

```bash
git config --global user.name "Nombre Apellido"
git config --global user.email "correo@institucional.edu.ec"
git config --global core.autocrlf input
```

El IDE debe importar el proyecto como Maven, usar el JDK del proyecto (21 o superior) y UTF-8. El repositorio se clona desde el IDE y se trabaja con ramas y Pull Requests sin salir del editor.

## Protección de `main`

En GitHub, la rama `main` debe exigir:

- Pull Request obligatorio antes de fusionar.
- Al menos una aprobación de un integrante distinto del autor.
- Pipeline de CI en verde.
- Sin pushes directos.
- Fusión con `Squash and merge`.

La captura de esta configuración se incluye en el informe del avance.

## Flujo de ramas y conflicto controlado

1. Crear una rama desde `main`: `git switch -c feature/entornos`.
2. Hacer commits pequeños y abrir un Pull Request.
3. Otro integrante revisa y aprueba.
4. Fusionar con `Squash and merge`.
5. Para el conflicto controlado, dos integrantes modifican la misma línea del `README.md` en ramas distintas; se fusiona el primer PR y el segundo se resuelve con la herramienta de tres paneles del IDE antes de confirmar.

La captura del conflicto resuelto se incluye en el informe.

## Diferencias conocidas entre entornos

- **H2 local/pruebas vs PostgreSQL preprod/producción:** H2 acepta tipos y funciones que PostgreSQL no; las consultas y las migraciones Flyway se validan en preproducción.
- **Esquema:** en local y pruebas Hibernate genera el esquema (`create-drop`); en `prod` se usa Flyway y `ddl-auto=validate`.
- **Consola H2:** habilitada solo en `dev`; deshabilitada en `prod`.
- **Credenciales:** en local se usan valores por defecto sin secreto; en preprod/prod se inyectan por variables de entorno.
- **TLS:** local usa HTTP; producción exige HTTPS a través del reverse proxy.
- **Logs:** local en nivel `DEBUG` para el paquete del proyecto; producción en nivel `INFO` o superior, sin datos personales.
- **Sesiones y réplicas:** producción con más de una réplica requiere sesión compartida (Spring Session JDBC) o sesiones pegajosas.
- **Zona horaria:** la aplicación persiste marcas de tiempo en UTC y presenta en `America/Guayaquil`; el contenedor debe configurarse con `TZ`.

## Comandos de referencia

```bash
./mvnw clean verify
./mvnw spring-boot:run
docker compose up --build
```

- Swagger UI: <http://localhost:8080/swagger-ui.html>
- Consola H2: <http://localhost:8080/h2-console>
- Health: <http://localhost:8080/actuator/health>
