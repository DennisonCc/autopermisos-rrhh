CREATE TABLE trabajadores (
    id VARCHAR(50) PRIMARY KEY,
    identificacion VARCHAR(30) NOT NULL UNIQUE,
    nombre VARCHAR(150) NOT NULL,
    empresa VARCHAR(100),
    area VARCHAR(100),
    fecha_ingreso DATE,
    area_procedencia VARCHAR(100)
);
