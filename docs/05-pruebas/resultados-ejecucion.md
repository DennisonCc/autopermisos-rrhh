# Resultados de ejecución

Actualizado: 2026-12-15T18:19:44-05:00

Se registran **55 casos**, 0 fallos, 0 errores y 0 omitidos.

Los resultados proceden de Surefire; las pruebas de rendimiento se ejecutaron por separado con su perfil Maven.

| Clase | Casos | Fallos | Errores |
|---|---:|---:|---:|
| AutopermisosRrhhApplicationTests | 2 | 0 | 0 |
| FlujoWebTest | 3 | 0 | 0 |
| PermisoControllerTest | 16 | 0 | 0 |
| SeguridadTest | 5 | 0 | 0 |
| PostgresIntegracionTest | 2 | 0 | 0 |
| BusquedaRendimientoTest | 1 | 0 | 0 |
| PermisoServiceTest | 11 | 0 | 0 |
| FuenteNoDisponibleTest | 1 | 0 | 0 |
| TrabajadorServiceTest | 6 | 0 | 0 |
| TrabajadorWebTest | 8 | 0 | 0 |

## Cobertura JaCoCo

| Servicio | Líneas cubiertas | Ramas cubiertas |
|---|---:|---:|
| TrabajadorService | 100.0 % | 100.0 % |
| PermisoService | 100.0 % | 90.0 % |

La cobertura corresponde al código implementado; no se atribuye cobertura a reglas de asignación o generación PDF todavía pendientes.

## Rendimiento

| Base | Usuarios | Solicitudes | Promedio ms | p95 ms | Máximo ms | Cumple < 2000 ms |
|---|---:|---:|---:|---:|---:|---|
| PostgreSQL | 5 | 100 | 180.79 | 322.74 | 380.27 | Sí |
| H2 | 5 | 100 | 93.29 | 135.54 | 182.16 | Sí |

Carga: 500 trabajadores, cinco cuentas y sesiones distintas, veinte búsquedas por cuenta. Se verifican el estado 200 y el contenido de cada respuesta. El calentamiento y el login se excluyen de la ventana medida. Cada JSON conserva fecha, Java, sistema y procesadores del equipo. Esta medición es local, no una garantía de producción.

## Validación funcional y aceptación

FlujoWebTest automatiza el recorrido de login, búsqueda, creación, edición y cancelación. La revisión visual del navegador y la persistencia tras reinicio se registran en revision-navegador.md.

La aprobación de aceptación por RRHH/docente sigue pendiente; no se deduce de la aprobación de las pruebas automáticas. Los formatos y PDF requieren implementación antes de ejecutar sus casos.

Evidencias: [casos CSV](evidencias/casos-ejecutados.csv), [suites JSON](evidencias/resumen-suites.json), JaCoCo y métricas en la carpeta evidencias.
