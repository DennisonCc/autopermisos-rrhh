# Base de datos implementada

La aplicación utiliza PostgreSQL 16 en el perfil `local`, con almacenamiento en el volumen Docker `autopermisos-local_rrhh_local_data`. La conexión local se publica únicamente en `127.0.0.1:5433`. Los perfiles `local` y `prod` aplican migraciones Flyway y validan el esquema con Hibernate; no usan `create-drop`.

## Tablas

| Tabla | Contenido | Reglas principales |
|---|---|---|
| trabajadores | Identificación, nombre, empresa, área, ingreso original y procedencia | Código primario e identificación única; permite datos laborales pendientes; consulta desde la interfaz |
| permisos | Copia de datos del trabajador, estado, creación, emisión y versión | Id generado, validaciones de entrada, estados limitados y bloqueo optimista |
| usuarios | Usuario, hash BCrypt de contraseña y rol | Usuario primario, contraseña sin texto plano y roles ANALISTA_RRHH o RESPONSABLE_RRHH |
| flyway_schema_history | Migraciones aplicadas | Control de versión y checksum |

`trabajador_id_externo` del permiso es una referencia lógica a la fuente de trabajadores. No se impone una clave foránea: el permiso conserva los datos de su registro y la fuente de trabajadores puede sustituirse mediante `TrabajadorSourcePort`. Un trabajador puede tener varios permisos.

## Migraciones

1. `V1__crear_tabla_permisos.sql`: permisos, restricción de estados e índices por trabajador y estado.
2. `V2__crear_tabla_trabajadores.sql`: trabajadores e identificación única.
3. `V3__crear_tabla_usuarios.sql`: usuarios, hash de contraseña y restricción de rol.

No se editan migraciones ya aplicadas. Las ampliaciones se realizan con una nueva versión.

## Arranque y conservación

`scripts/iniciar-local.ps1` prepara `.env`, inicia PostgreSQL y ejecuta Spring Boot. Los datos iniciales se cargan cuando las tablas de trabajadores y permisos están vacías. El usuario inicial se aprovisiona si no existe; después se autentica contra la tabla usuarios.

El volumen conserva la información al reiniciar Java o detener el contenedor. `docker compose stop` y `docker compose down` conservan el volumen; añadir `-v` a down lo elimina y no forma parte del recorrido normal.

## Bases de prueba separadas

- `autopermisos`: datos de la aplicación.
- `autopermisos_test`: integración, migraciones y transacciones de prueba.
- `autopermisos_carga`: ensayo de rendimiento; se prepara y descarta el esquema de esa base durante la prueba.

La suite habitual utiliza H2 en memoria, aislada de PostgreSQL. No se ejecuta limpieza automática sobre la base de la aplicación.

## Consultas de verificación

```sql
SELECT version, description, success FROM flyway_schema_history ORDER BY installed_rank;
SELECT COUNT(*) FROM trabajadores;
SELECT estado, COUNT(*) FROM permisos GROUP BY estado;
SELECT username, rol FROM usuarios;
```

Las contraseñas de conexión y aprovisionamiento se mantienen en `.env` local excluido de Git. El código del proyecto y sus imágenes Docker no incluyen ese archivo.
