SELECT 'CREATE DATABASE universidad OWNER juan'
WHERE NOT EXISTS (
    SELECT 1
    FROM pg_database
    WHERE datname = 'universidad'
)
\gexec

\connect universidad

CREATE TABLE IF NOT EXISTS estudiantes (
    id SERIAL PRIMARY KEY,
    matricula VARCHAR(20) NOT NULL UNIQUE,
    nombre VARCHAR(120) NOT NULL,
    apellido_paterno VARCHAR(120) NOT NULL,
    apellido_materno VARCHAR(120) NOT NULL,
    plantel VARCHAR(120) NOT NULL,
    materias_inscritas INTEGER NOT NULL CHECK (materias_inscritas >= 0),
    correo VARCHAR(180) NOT NULL UNIQUE
);

CREATE INDEX IF NOT EXISTS idx_estudiantes_nombre
    ON estudiantes (apellido_paterno, apellido_materno, nombre);

GRANT CONNECT ON DATABASE universidad TO juan;
GRANT USAGE ON SCHEMA public TO juan;
GRANT SELECT, INSERT, UPDATE, DELETE ON TABLE estudiantes TO juan;
GRANT USAGE, SELECT ON SEQUENCE estudiantes_id_seq TO juan;
