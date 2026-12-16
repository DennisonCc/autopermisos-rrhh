# Pruebas

En esta fase se define la estrategia de aseguramiento de calidad.

La estrategia ampliada y su ejecución están en [plan de pruebas](plan-y-resultados.md), [resultados consolidados](resultados-ejecucion.md) y [revisión real del navegador](revision-navegador.md). Incluyen unidad, integración H2/PostgreSQL, funcionalidad, seguridad y carga con cinco usuarios.

## Estrategia actual

- Pruebas de contexto y health check con `@SpringBootTest`.
- Pruebas de integración del CRUD con `MockMvc`, H2 y el perfil `test`.
- Datos independientes por prueba mediante limpieza del repositorio en `@BeforeEach`.
- Validación del contrato HTTP por código de estado y cuerpo JSON.

## Matriz de pruebas del módulo de permisos

| Caso | Método y ruta | Resultado esperado |
|---|---|---|
| Crear permiso válido | `POST /api/v1/permisos` | `201`, estado `BORRADOR`, versión `0`, `Location` consultable |
| Listar y consultar | `GET /api/v1/permisos` y `/{id}` | `200` con el permiso creado |
| Crear con campos vacíos y fecha futura | `POST /api/v1/permisos` | `400` con detalles por campo |
| Consultar identificador inexistente | `GET /api/v1/permisos/999999` | `404` |
| Cancelar un permiso emitido | `PATCH /api/v1/permisos/{id}/cancelar` | `409` |
| Actualizar un permiso cancelado | `PUT /api/v1/permisos/{id}` | `409` |
| Actualizar un permiso en borrador | `PUT /api/v1/permisos/{id}` | `200` con los datos nuevos |
| Filtrar por estado | `GET /api/v1/permisos?estado=BORRADOR` | `200`, solo coincidencias ordenadas; sin coincidencias, lista vacía |
| Cancelar un borrador o permiso en revisión | `PATCH /api/v1/permisos/{id}/cancelar` | `200`, estado `CANCELADO` persistido |
| Cancelar un permiso cancelado | `PATCH /api/v1/permisos/{id}/cancelar` | `409`, datos conservados |
| Actualizar un permiso emitido o en revisión | `PUT /api/v1/permisos/{id}` | `409`, datos conservados |
| Actualizar o cancelar un id inexistente | `PUT /{id}` y `PATCH /{id}/cancelar` | `404` |
| Estado desconocido o id no numérico | `GET` con parámetro inválido | `400` con ProblemDetail |
| JSON malformado | `POST /api/v1/permisos` | `400` con ProblemDetail |

Se comprueba también el tipo `application/problem+json` y los campos `status`, `title`, `detail` e `instance` en las respuestas de error. Las ejecuciones parametrizadas cubren los distintos estados del permiso. Esta matriz describe los resultados esperados de pruebas automatizadas; las capturas y la columna de resultados de Swagger se documentarán en el informe del taller.

## Comando

```bash
./mvnw clean verify
```

El reporte de Surefire se genera en `target/surefire-reports/` y el pipeline de GitHub Actions lo publica como artefacto durante siete días.

## Pruebas manuales en preproducción

1. Definir `DB_PASSWORD` en el entorno o en `.env` local y levantar PostgreSQL y la aplicación con `docker compose up --build`.
2. Verificar `GET /api/v1/health`.
3. Crear un permiso y comprobar que Flyway creó la tabla `permisos`.
4. Detener con `docker compose down`. Si se decide eliminar los datos de prueba, añadir `-v`; esa opción borra el volumen de PostgreSQL.
