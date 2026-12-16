ALTER TABLE permisos ADD COLUMN IF NOT EXISTS identificacion VARCHAR(30);
ALTER TABLE permisos ADD COLUMN IF NOT EXISTS empresa_actual_nombre VARCHAR(120);
ALTER TABLE permisos ADD COLUMN IF NOT EXISTS area_actual_nombre VARCHAR(120);
ALTER TABLE permisos ADD COLUMN IF NOT EXISTS area_procedencia_nombre VARCHAR(120);
ALTER TABLE permisos ADD COLUMN IF NOT EXISTS antiguedad_meses INTEGER;
ALTER TABLE permisos ADD COLUMN IF NOT EXISTS regla_codigo VARCHAR(30);
ALTER TABLE permisos ADD COLUMN IF NOT EXISTS regla_version INTEGER;
ALTER TABLE permisos ADD COLUMN IF NOT EXISTS usuario_creador VARCHAR(80);
ALTER TABLE permisos ADD COLUMN IF NOT EXISTS usuario_emisor VARCHAR(80);

CREATE TABLE IF NOT EXISTS trabajadores (
    id BIGSERIAL PRIMARY KEY,
    trabajador_id_externo VARCHAR(50) NOT NULL UNIQUE,
    identificacion VARCHAR(20) NOT NULL,
    nombre_completo VARCHAR(150) NOT NULL,
    empresa_actual_codigo VARCHAR(20) NOT NULL,
    empresa_actual_nombre VARCHAR(120) NOT NULL,
    area_actual_codigo VARCHAR(20) NOT NULL,
    area_actual_nombre VARCHAR(120) NOT NULL,
    fecha_ingreso DATE NOT NULL,
    area_procedencia_codigo VARCHAR(20),
    area_procedencia_nombre VARCHAR(120)
);

CREATE INDEX IF NOT EXISTS idx_trabajadores_identificacion ON trabajadores (identificacion);
CREATE INDEX IF NOT EXISTS idx_trabajadores_nombre ON trabajadores (nombre_completo);

CREATE TABLE IF NOT EXISTS formatos_permiso (
    id BIGSERIAL PRIMARY KEY,
    codigo VARCHAR(20) NOT NULL UNIQUE,
    nombre VARCHAR(150) NOT NULL,
    descripcion VARCHAR(500),
    plantilla_codigo VARCHAR(50) NOT NULL,
    version_plantilla INTEGER NOT NULL DEFAULT 1,
    activo BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS reglas_asignacion (
    id BIGSERIAL PRIMARY KEY,
    codigo VARCHAR(30) NOT NULL,
    version_regla INTEGER NOT NULL DEFAULT 1,
    empresa_actual_codigo VARCHAR(20) NOT NULL,
    area_procedencia_codigo VARCHAR(20) NOT NULL,
    antiguedad_min_meses INTEGER NOT NULL DEFAULT 0,
    antiguedad_max_meses INTEGER,
    vigente_desde DATE NOT NULL,
    vigente_hasta DATE,
    prioridad INTEGER NOT NULL DEFAULT 100,
    activa BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE INDEX IF NOT EXISTS idx_reglas_busqueda
    ON reglas_asignacion (empresa_actual_codigo, area_procedencia_codigo, activa);

CREATE TABLE IF NOT EXISTS regla_formatos (
    id BIGSERIAL PRIMARY KEY,
    regla_id BIGINT NOT NULL REFERENCES reglas_asignacion(id) ON DELETE CASCADE,
    formato_id BIGINT NOT NULL REFERENCES formatos_permiso(id),
    orden INTEGER NOT NULL,
    CONSTRAINT uk_regla_formato_orden UNIQUE (regla_id, orden)
);

CREATE TABLE IF NOT EXISTS permiso_formatos (
    id BIGSERIAL PRIMARY KEY,
    permiso_id BIGINT NOT NULL REFERENCES permisos(id) ON DELETE CASCADE,
    formato_codigo VARCHAR(20) NOT NULL,
    formato_nombre VARCHAR(150) NOT NULL,
    orden INTEGER NOT NULL,
    plantilla_version INTEGER NOT NULL DEFAULT 1,
    nombre_trabajador VARCHAR(150) NOT NULL,
    area_actual VARCHAR(120) NOT NULL,
    fecha_emision_texto VARCHAR(30)
);

CREATE INDEX IF NOT EXISTS idx_permiso_formatos_permiso ON permiso_formatos (permiso_id);
