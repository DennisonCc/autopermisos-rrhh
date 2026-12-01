# Hoja de decisiones del proyecto

| Campo | Decisión |
|---|---|
| Proyecto | Sistema de Autopermisos RRHH |
| Repositorio | <https://github.com/DennisonCc/autopermisos-rrhh> |
| Docente / Product Owner | Ing. Nancy Betancourt |
| Integrantes | Dennison Chalacan, Jeffrey Manobanda, Fernando Tipan |
| Fecha | 2026-11-17 |

## 1. Problema y usuario principal

El área de Recursos Humanos elabora los permisos laborales de forma manual: busca al trabajador, identifica empresa actual, antigüedad y área de procedencia, selecciona uno de tres formatos y digita los datos. El proceso tarda entre 5 y 10 minutos por permiso y produce errores de selección y digitación.

El usuario principal es el **Analista de RRHH**; el **Responsable de RRHH** hereda sus funciones y podrá consultar el historial. El sistema automatiza la preparación y emisión de los tres formatos, sin modificar los datos laborales del trabajador.

## 2. Decisiones del avance

| Decisión | Respuesta del proyecto |
|---|---|
| Nombre del paquete base | `com.autopermisos.rrhh` |
| Artifact Maven | `autopermisos-rrhh` |
| Entidad principal de este avance | `Permiso` (solicitud de permiso laboral) |
| Atributos (mínimo 4) y tipo | `id` (Long, generado); `trabajadorIdExterno` (texto); `nombreTrabajador` (texto); `empresaActualCodigo` (texto); `areaActualCodigo` (texto); `fechaIngreso` (fecha); `areaProcedenciaCodigo` (texto opcional); `estado` (enum); `fechaCreacion` (timestamp); `fechaHoraEmision` (timestamp opcional); `version` (Long para bloqueo optimista) |
| Atributo único o estado | `estado` con valores `BORRADOR`, `EN_REVISION`, `EMITIDO`, `CANCELADO`. No se usa un código único en este avance porque un trabajador puede tener varios permisos |
| Validaciones de entrada (mínimo 2) | `trabajadorIdExterno` obligatorio, máximo 50; `nombreTrabajador` obligatorio, máximo 150; `empresaActualCodigo` obligatorio, máximo 20; `areaActualCodigo` obligatorio, máximo 20; `fechaIngreso` obligatoria y no futura; `areaProcedenciaCodigo` opcional, máximo 20 |
| Regla de negocio | Un permiso solo se puede modificar mientras está en `BORRADOR`; un permiso `EMITIDO` es inmutable y no se puede cancelar. Se responde `409 Conflict` cuando se viola la regla |
| Casos de uso que cubre | Base de CU-004 Preparar formatos, CU-005 Revisar formatos y CU-006 Confirmar emisión; la asignación de formatos y el PDF son la operación central de la entrega final |
| Endpoints | `GET /api/v1/permisos`; `GET /api/v1/permisos/{id}`; `POST /api/v1/permisos`; `PUT /api/v1/permisos/{id}`; `PATCH /api/v1/permisos/{id}/cancelar` |
| Datos de ejemplo (3 registros) | Ana María Pérez, `T-00123`, EMP-02 / AREA-OPE, ingreso 2019-03-15, BORRADOR; Luis Gómez, `T-00456`, EMP-01 / AREA-ADM, ingreso 2021-07-01, CANCELADO; María López, `T-00789`, EMP-03 / AREA-VEN, ingreso 2018-01-10, BORRADOR |
| Operación central (entrega final) | Determinar automáticamente los tres formatos según empresa, antigüedad y área de procedencia, revisar y generar el PDF |

### Justificación de la entidad

`Permiso` es la entidad central del proyecto y la que concentra los casos de uso de gestión del avance. No se eligió `Trabajador` porque sus datos son una fuente externa de solo lectura y su modificación está fuera del alcance. No se eligió `Formato` porque es un catálogo de apoyo y no la entidad que representa el proceso de negocio. La operación que cruza reglas, formatos y PDF queda para la entrega final; en este avance se construye el CRUD y las reglas de estado que la soportan.

## 3. Roles del equipo

| Integrante | Rol en el avance | Lidera | Revisa los PR de |
|---|---|---|---|
| Dennison Chalacan | Entornos e integración | Parte 1 | Jeffrey |
| Jeffrey Manobanda | Construcción | Parte 2 | Fernando |
| Fernando Tipan | API | Parte 3 | Dennison |

Los tres integrantes programan y revisan. El líder de una parte no aprueba su propio PR.

## 4. Flujo de trabajo

- Rama principal protegida: `main`.
- Ramas: `tipo/numero-descripcion`, por ejemplo `feature/12-permiso-crud`.
- Commits: `tipo: descripción (#issue)`, por ejemplo `feat: agrega CRUD de permisos (#12)`.
- Pull Request con al menos una revisión de un integrante distinto del autor.
- Fusión con `Squash and merge`.
- Versionado semántico: `v0.1.0`, `v1.0`, `v1.1`.

## 5. Criterios de terminado del avance

- [x] Hoja de decisiones completada.
- [x] Entornos documentados sin valores de credenciales.
- [ ] Proyecto compila con `./mvnw clean verify` desde un clon limpio.
- [ ] Swagger UI muestra los endpoints del módulo.
- [ ] Perfiles `dev`, `test` y `prod` configurados.
- [ ] CRUD con validaciones, regla de negocio y manejo de errores.
- [ ] Datos de ejemplo en perfil `dev`.
- [ ] Pruebas de 201, 400, 404 y 409.
- [ ] Al menos tres PR revisados y commits de los tres integrantes.
