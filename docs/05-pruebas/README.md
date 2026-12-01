# Pruebas

En esta fase se define la estrategia de aseguramiento de calidad.

## Estrategia actual

- Pruebas de contexto y health check con `@SpringBootTest`.
- Pruebas de integración del CRUD con `MockMvc`, H2 y el perfil `test`.
- Datos independientes por prueba mediante limpieza del repositorio en `@BeforeEach`.
- Validación del contrato HTTP por código de estado y cuerpo JSON.

## Matriz de pruebas del módulo de permisos

| Caso | Método y ruta | Resultado esperado |
|---|---|---|
| Crear permiso válido | `POST /api/v1/permisos` | `201`, estado `BORRADOR`, versión `0` |
| Listar y consultar | `GET /api/v1/permisos` y `/{id}` | `200` con el permiso creado |
| Crear con campos vacíos y fecha futura | `POST /api/v1/permisos` | `400` con detalles por campo |
| Consultar identificador inexistente | `GET /api/v1/permisos/999999` | `404` |
| Cancelar un permiso emitido | `PATCH /api/v1/permisos/{id}/cancelar` | `409` |
| Actualizar un permiso cancelado | `PUT /api/v1/permisos/{id}` | `409` |
| Actualizar un permiso en borrador | `PUT /api/v1/permisos/{id}` | `200` con los datos nuevos |

## Comando

```bash
./mvnw clean verify
```

El reporte de Surefire se genera en `target/surefire-reports/` y el pipeline de GitHub Actions lo publica como artefacto durante siete días.

## Pruebas manuales en preproducción

1. Levantar PostgreSQL y la aplicación con `docker compose up --build`.
2. Verificar `GET /api/v1/health`.
3. Crear un permiso y comprobar que Flyway creó la tabla `permisos`.
4. Ejecutar `docker compose down -v` para limpiar el volumen de prueba.
