CREATE TABLE usuarios (
    username VARCHAR(80) PRIMARY KEY,
    password_hash VARCHAR(100) NOT NULL,
    rol VARCHAR(40) NOT NULL,
    CONSTRAINT ck_usuarios_rol CHECK (rol IN ('ANALISTA_RRHH', 'RESPONSABLE_RRHH'))
);
