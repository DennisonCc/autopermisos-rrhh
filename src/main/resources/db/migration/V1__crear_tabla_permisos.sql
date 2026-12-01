CREATE TABLE permisos (
    id BIGSERIAL PRIMARY KEY,
    trabajador_id_externo VARCHAR(50) NOT NULL,
    nombre_trabajador VARCHAR(150) NOT NULL,
    empresa_actual_codigo VARCHAR(20) NOT NULL,
    area_actual_codigo VARCHAR(20) NOT NULL,
    fecha_ingreso DATE NOT NULL,
    area_procedencia_codigo VARCHAR(20),
    estado VARCHAR(20) NOT NULL,
    fecha_creacion TIMESTAMP WITH TIME ZONE NOT NULL,
    fecha_hora_emision TIMESTAMP WITH TIME ZONE,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT ck_permisos_estado CHECK (estado IN ('BORRADOR', 'EN_REVISION', 'EMITIDO', 'CANCELADO'))
);

CREATE INDEX idx_permisos_trabajador ON permisos (trabajador_id_externo);
CREATE INDEX idx_permisos_estado ON permisos (estado);
