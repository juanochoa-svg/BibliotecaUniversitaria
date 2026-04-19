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

CREATE TEMP TABLE estudiantes_importacion (
    matricula TEXT,
    nombre TEXT,
    apellido_paterno TEXT,
    apellido_materno TEXT,
    plantel TEXT,
    materias_inscritas TEXT,
    correo TEXT
);

\copy estudiantes_importacion (matricula, nombre, apellido_paterno, apellido_materno, plantel, materias_inscritas, correo) FROM './usuarios_uacm_1000.txt' WITH (FORMAT csv, HEADER true, DELIMITER ';')

TRUNCATE TABLE estudiantes RESTART IDENTITY;

INSERT INTO estudiantes (
    matricula,
    nombre,
    apellido_paterno,
    apellido_materno,
    plantel,
    materias_inscritas,
    correo
)
SELECT
    trim(matricula),
    trim(nombre),
    trim(apellido_paterno),
    trim(apellido_materno),
    trim(plantel),
    trim(materias_inscritas)::INTEGER,
    trim(correo)
FROM estudiantes_importacion;

CREATE INDEX IF NOT EXISTS idx_estudiantes_nombre
    ON estudiantes (apellido_paterno, apellido_materno, nombre);

GRANT SELECT, INSERT, UPDATE, DELETE ON TABLE estudiantes TO juan;
GRANT USAGE, SELECT ON SEQUENCE estudiantes_id_seq TO juan;
