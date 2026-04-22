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

CREATE TABLE IF NOT EXISTS ejemplares_libro (
    id SERIAL PRIMARY KEY,
    libro_id INTEGER NOT NULL REFERENCES libros(id) ON DELETE CASCADE,
    numero_ejemplar INTEGER NOT NULL,
    tipo VARCHAR(30) NOT NULL,
    estado VARCHAR(30) NOT NULL,
    plantel VARCHAR(120) NOT NULL,
    nota VARCHAR(255),
    CONSTRAINT uq_ejemplar_por_libro UNIQUE (libro_id, numero_ejemplar),
    CONSTRAINT ck_tipo_ejemplar CHECK (tipo IN ('CONSULTA', 'PRESTAMO')),
    CONSTRAINT ck_estado_ejemplar CHECK (estado IN ('DISPONIBLE', 'PRESTADO', 'NO_DISPONIBLE'))
);

CREATE INDEX IF NOT EXISTS idx_ejemplares_libro_libro_id
    ON ejemplares_libro (libro_id);

CREATE INDEX IF NOT EXISTS idx_ejemplares_libro_plantel
    ON ejemplares_libro (plantel);

DO $$
DECLARE
    libro RECORD;
    planteles TEXT[] := ARRAY[
        'San Lorenzo Tezonco',
        'Cuautepec',
        'Centro Histórico',
        'Del Valle',
        'Casa Libertad'
    ];
    primer_plantel INTEGER;
    segundo_plantel INTEGER;
    planteles_libro INTEGER[];
    indice_plantel INTEGER;
    numero INTEGER;
    extras INTEGER;
BEGIN
    FOR libro IN
        SELECT id
        FROM libros l
        WHERE NOT EXISTS (
            SELECT 1
            FROM ejemplares_libro e
            WHERE e.libro_id = l.id
        )
        ORDER BY id
    LOOP
        primer_plantel := ((libro.id - 1) % array_length(planteles, 1)) + 1;
        segundo_plantel := ((primer_plantel + 1) % array_length(planteles, 1)) + 1;
        planteles_libro := ARRAY[primer_plantel, segundo_plantel];
        numero := 1;

        FOREACH indice_plantel IN ARRAY planteles_libro
        LOOP
            INSERT INTO ejemplares_libro (libro_id, numero_ejemplar, tipo, estado, plantel, nota)
            VALUES (libro.id, numero, 'CONSULTA', 'DISPONIBLE', planteles[indice_plantel], 'Solo consulta en biblioteca')
            ON CONFLICT (libro_id, numero_ejemplar) DO NOTHING;
            numero := numero + 1;

            INSERT INTO ejemplares_libro (libro_id, numero_ejemplar, tipo, estado, plantel, nota)
            VALUES (libro.id, numero, 'PRESTAMO', 'DISPONIBLE', planteles[indice_plantel], 'Consulta y préstamo')
            ON CONFLICT (libro_id, numero_ejemplar) DO NOTHING;
            numero := numero + 1;
        END LOOP;

        extras := libro.id % 3;
        FOR extra IN 1..extras
        LOOP
            indice_plantel := planteles_libro[((extra - 1) % array_length(planteles_libro, 1)) + 1];
            INSERT INTO ejemplares_libro (libro_id, numero_ejemplar, tipo, estado, plantel, nota)
            VALUES (libro.id, numero, 'PRESTAMO', 'DISPONIBLE', planteles[indice_plantel], 'Consulta y préstamo')
            ON CONFLICT (libro_id, numero_ejemplar) DO NOTHING;
            numero := numero + 1;
        END LOOP;
    END LOOP;
END $$;

UPDATE libros l
SET ejemplares_totales = conteos.total,
    prestados = conteos.prestados,
    disponibles = conteos.disponibles
FROM (
    SELECT
        libro_id,
        COUNT(*) AS total,
        COUNT(*) FILTER (WHERE estado = 'PRESTADO') AS prestados,
        COUNT(*) FILTER (WHERE tipo = 'PRESTAMO' AND estado = 'DISPONIBLE') AS disponibles
    FROM ejemplares_libro
    GROUP BY libro_id
) conteos
WHERE l.id = conteos.libro_id;
