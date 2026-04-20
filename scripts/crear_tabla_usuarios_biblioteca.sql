\connect libros

CREATE TABLE IF NOT EXISTS usuarios_biblioteca (
    id SERIAL PRIMARY KEY,
    estudiante_id_universidad INTEGER NOT NULL,
    matricula VARCHAR(20) NOT NULL UNIQUE,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_registro DATE NOT NULL DEFAULT CURRENT_DATE
);

CREATE INDEX IF NOT EXISTS idx_usuarios_biblioteca_matricula
    ON usuarios_biblioteca (matricula);

CREATE INDEX IF NOT EXISTS idx_usuarios_biblioteca_estudiante
    ON usuarios_biblioteca (estudiante_id_universidad);
