# Autopermisos RRHH

Aplicación de Recursos Humanos para consultar trabajadores y administrar borradores de permisos laborales.

## Ejecutar con PostgreSQL

Requisitos: Java 21, Git y Docker Desktop en ejecución. El proyecto incluye Maven Wrapper.

```powershell
.\scripts\iniciar-local.ps1
```

El script crea `.env` local si no existe, inicia PostgreSQL 16 en el puerto 5433 y ejecuta la aplicación con el perfil `local`. Abre http://localhost:8080. Para usar otro puerto:

```powershell
.\scripts\iniciar-local.ps1 -Puerto 8082
```

Acceso inicial: usuario `analista`, contraseña `DemoRRHH2026!`. Las credenciales se configuran en `.env` mediante `RRHH_USER` y `RRHH_PASSWORD`. El usuario se aprovisiona la primera vez y su contraseña se almacena como BCrypt en la tabla `usuarios`. Cambiar las variables después no sobrescribe un usuario existente.

Los trabajadores, usuarios y permisos se guardan en PostgreSQL. Flyway aplica las migraciones y Hibernate valida el esquema. Los registros iniciales de trabajadores y permisos se cargan solamente cuando sus tablas están vacías; reiniciar la aplicación no los elimina ni duplica.

Para detener PostgreSQL conservando la información:

```powershell
docker compose -p autopermisos-local -f compose.local.yml stop
```

## Funciones

- Inicio de sesión, cierre de sesión y acceso por roles de RRHH.
- Inicio con indicadores de trabajadores, empresas, fichas incompletas y borradores.
- Búsqueda por nombre, identificación o código y ficha laboral con antigüedad desde el ingreso original.
- Alertas por datos incompletos, búsquedas sin resultados y fallos de la fuente de trabajadores.
- Listado y filtro de permisos por estado, creación de borradores, edición y cancelación con confirmación.
- Validación de formularios y respuestas API `ProblemDetail`.
- Swagger autenticado con CSRF: http://localhost:8080/swagger-ui.html.

La asignación de los tres formatos, la emisión y la generación de PDF corresponden a la siguiente etapa. Un borrador no constituye un permiso emitido.

## Pruebas y cobertura

```powershell
.\mvnw.cmd clean verify
.\mvnw.cmd -Prendimiento test
.\scripts\probar-postgres.ps1
.\scripts\probar-rendimiento-postgres.ps1
```

El primer comando ejecuta las pruebas unitarias, de integración, funcionales y de seguridad con H2 aislado. JaCoCo genera `target/site/jacoco/index.html`; Surefire guarda resultados en `target/surefire-reports`.

El perfil `rendimiento` ejecuta únicamente la carga de cinco usuarios autenticados, 100 búsquedas y 500 trabajadores. Los resultados quedan en `target/rendimiento/resultado.json`. El script PostgreSQL utiliza la base independiente `autopermisos_test` y no limpia la base de la aplicación.

Consultar [plan y ejecución de pruebas](docs/05-pruebas/plan-y-resultados.md) y [resultados registrados](docs/05-pruebas/resultados-ejecucion.md).

El modelo implementado y las bases independientes se describen en [base de datos](docs/03-diseno/base-de-datos.md). Las capturas y la comprobación de persistencia están en [revisión del navegador](docs/05-pruebas/revision-navegador.md).

## Perfiles

| Perfil | Base y esquema | Uso |
|---|---|---|
| local | PostgreSQL persistente, Flyway y validate | Uso local habitual |
| dev | H2 en memoria, create-drop | Desarrollo sin Docker |
| test | H2 aislado, create-drop | Pruebas automáticas |
| prod | PostgreSQL, Flyway y validate | Despliegue |

El perfil predeterminado es `local`, con PostgreSQL persistente. La aplicación lee `.env` local si existe. Usa `scripts/iniciar-local.ps1` para preparar la base y arrancar. Para desarrollar con H2, selecciona explícitamente `dev` con `-Dspring-boot.run.profiles=dev`. La consola H2 existe solo en `dev`, requiere sesión de RRHH y usa `jdbc:h2:mem:autopermisos`, usuario `sa` y contraseña vacía. No se habilita en `local` ni `prod`.

Variables: `DB_URL`, `DB_USER`, `DB_PASSWORD`, `RRHH_USER`, `RRHH_PASSWORD`, `SERVER_PORT` y `SPRING_PROFILES_ACTIVE`. `.env` no se versiona. Hay una plantilla `.env.example` sin secretos.

## API del taller

| Método | Ruta | Resultado |
|---|---|---|
| GET | /api/v1/permisos | Listado ordenado; filtro opcional `?estado=BORRADOR` |
| GET | /api/v1/permisos/{id} | Consulta o 404 |
| POST | /api/v1/permisos | 201, BORRADOR y Location |
| PUT | /api/v1/permisos/{id} | Actualiza BORRADOR; otros estados, 409 |
| PATCH | /api/v1/permisos/{id}/cancelar | Cancela BORRADOR o EN_REVISION |

La API exige sesión y un token CSRF para escribir. Swagger lo envía mediante la cookie `XSRF-TOKEN` y el encabezado `X-XSRF-TOKEN`. Los formularios mantienen su token enmascarado. Los errores tienen tipo `application/problem+json`, con `status`, `title`, `detail` e `instance`; la validación añade `detalles` por campo. El POST devuelve la ruta consultable del recurso en `Location`.

## Equipo

- Dennison Chalacan: entornos e integración.
- Jeffrey Manobanda: construcción, Maven y datos.
- Fernando Tipan: API y manejo de errores.

## Documentación y entregas

- [Guion de la primera versión](docs/entrega/primera-version-funcional.md).
- [Revisión del taller](docs/entrega/verificacion-taller-avance1.md).
- [Informe del taller CRUD](docs/entrega/T3_Avance1_Grupo6_AutopermisosRRHH.pdf).
- [Decisiones](docs/proceso/DECISIONES.md) y [entornos](docs/proceso/ENTORNOS.md).

El informe del taller y sus capturas corresponden a su ejecución original; esta rama integra aquellos ajustes con la interfaz y la seguridad. Las nuevas pruebas se documentan por separado con sus resultados actuales. Para la entrega en GitHub deben revisarse e integrarse los cambios mediante PR, conforme a CONTRIBUTING.md.
