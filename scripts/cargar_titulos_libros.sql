\connect libros

CREATE TABLE IF NOT EXISTS libros (
    id SERIAL PRIMARY KEY,
    titulo VARCHAR(255) NOT NULL,
    autor VARCHAR(500) NOT NULL,
    anio VARCHAR(50),
    edicion VARCHAR(50),
    lugar VARCHAR(255),
    ejemplares_totales INTEGER NOT NULL DEFAULT 1,
    prestados INTEGER NOT NULL DEFAULT 0,
    disponibles INTEGER NOT NULL DEFAULT 1
);

CREATE TEMP TABLE titulos_libros_importacion (
    titulo TEXT,
    autor TEXT,
    anio TEXT,
    edicion TEXT,
    lugar TEXT
);

\copy titulos_libros_importacion (titulo, autor, anio, edicion, lugar) FROM './Títulos libros.txt' WITH (FORMAT csv, HEADER true, DELIMITER ';')

INSERT INTO libros (
    titulo,
    autor,
    anio,
    edicion,
    lugar,
    ejemplares_totales,
    prestados,
    disponibles
)
SELECT
    trim(titulo),
    trim(autor),
    trim(anio),
    trim(edicion),
    trim(lugar),
    1,
    0,
    1
FROM titulos_libros_importacion importacion
WHERE NOT EXISTS (
    SELECT 1
    FROM libros existente
    WHERE existente.titulo = trim(importacion.titulo)
      AND existente.autor = trim(importacion.autor)
      AND existente.anio = trim(importacion.anio)
      AND existente.edicion = trim(importacion.edicion)
      AND existente.lugar = trim(importacion.lugar)
);
