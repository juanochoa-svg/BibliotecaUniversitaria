package uso.proyectoconstsoftware.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.StringJoiner;
import uso.proyectoconstsoftware.model.EjemplarLibro;
import uso.proyectoconstsoftware.model.estados.EstadoLibro;
import uso.proyectoconstsoftware.model.estados.TipoEjemplar;
import uso.proyectoconstsoftware.util.ConexionBibliotecaBD;

public class EjemplarLibroRepository {
    
    public boolean agregarEjemplar(EjemplarLibro ejemplar) {
      String sql = """
                   INSERT INTO ejemplares_libro (libro_id, numero_ejemplar, tipo, estado, plantel, nota)
                   VALUES (?, ?, ?, ?, ?, ?)
                   """;

      try (Connection conexion = ConexionBibliotecaBD.obtenerConexion();
           PreparedStatement ps = conexion.prepareStatement(sql)) {

          ps.setInt(1, ejemplar.getLibroId());
          ps.setInt(2, ejemplar.getNumeroEjemplar());
          ps.setString(3, ejemplar.getTipo().name());
          ps.setString(4, ejemplar.getEstado().name());
          ps.setString(5, ejemplar.getPlantel());
          ps.setString(6, ejemplar.getNota());

          int filasAgregadas = ps.executeUpdate();
          return filasAgregadas > 0;

      } catch (SQLException e) {
          System.out.println("Error al agregar el ejemplar: " + e.getMessage());
          return false;
      }
  }


    
    public List<EjemplarLibro> verListaDeEjemplares(int id){
        String sql = """
                     SELECT *
                     FROM ejemplares_libro
                     WHERE libro_id = ?
                     ORDER BY numero_ejemplar
                     """;
        
        List<EjemplarLibro> listaDeEjemplares = new ArrayList<>();
        
        try (Connection conexion = ConexionBibliotecaBD.obtenerConexion();
            PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    EjemplarLibro ejemplar = new EjemplarLibro(
                            rs.getInt("id"),
                            rs.getInt("libro_id"),
                            rs.getInt("numero_ejemplar"),
                            TipoEjemplar.valueOf(rs.getString("tipo")),
                            EstadoLibro.valueOf(rs.getString("estado")),
                            rs.getString("plantel"),
                            rs.getString("nota")
                    );

                    listaDeEjemplares.add(ejemplar);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al listar los ejemplares: " + e.getMessage());
        }
        
        

        return listaDeEjemplares;
    }
    
    /*

    public static final String TABLA = "ejemplares_libro";

    private static final String[] PLANTELES = {
            "San Lorenzo Tezonco",
            "Cuautepec",
            "Centro Histórico",
            "Del Valle",
            "Casa Libertad"
    };

    public List<EjemplarLibro> listarPorLibroId(int libroId) {
        try (Connection conexion = ConexionBibliotecaBD.obtenerConexion()) {
            asegurarEstructuraYDatos(conexion);
            return listarPorLibroId(conexion, libroId);
        } catch (SQLException e) {
            System.out.println("Error al listar ejemplares: " + e.getMessage());
            return List.of();
        }
    }

    public List<EjemplarLibro> listarPorLibroId(Connection conexion, int libroId) throws SQLException {
        try (PreparedStatement ps = conexion.prepareStatement("""
                SELECT id, libro_id, numero_ejemplar, tipo, estado, plantel, nota
                FROM ejemplares_libro
                WHERE libro_id = ?
                ORDER BY numero_ejemplar
                """)) {
            ps.setInt(1, libroId);

            try (ResultSet rs = ps.executeQuery()) {
                List<EjemplarLibro> ejemplares = new ArrayList<>();
                while (rs.next()) {
                    ejemplares.add(crearObjetoEjemplar(rs));
                }
                return ejemplares;
            }
        }
    }

    public Map<Integer, List<EjemplarLibro>> listarPorLibrosIds(Connection conexion, List<Integer> librosIds) throws SQLException {
        if (librosIds == null || librosIds.isEmpty()) {
            return Map.of();
        }

        StringJoiner placeholders = new StringJoiner(", ");
        for (int i = 0; i < librosIds.size(); i++) {
            placeholders.add("?");
        }

        String sql = """
                SELECT id, libro_id, numero_ejemplar, tipo, estado, plantel, nota
                FROM ejemplares_libro
                WHERE libro_id IN (%s)
                ORDER BY libro_id, numero_ejemplar
                """.formatted(placeholders);

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            int indice = 1;
            for (Integer libroId : librosIds) {
                ps.setInt(indice++, libroId);
            }

            try (ResultSet rs = ps.executeQuery()) {
                Map<Integer, List<EjemplarLibro>> ejemplaresPorLibro = new LinkedHashMap<>();
                while (rs.next()) {
                    int libroId = rs.getInt("libro_id");
                    ejemplaresPorLibro.computeIfAbsent(libroId, id -> new ArrayList<>())
                            .add(crearObjetoEjemplar(rs));
                }
                return ejemplaresPorLibro;
            }
        }
    }

    public Map<Integer, Set<String>> listarPlantelesPorLibro() {
        try (Connection conexion = ConexionBibliotecaBD.obtenerConexion()) {
            asegurarEstructuraYDatos(conexion);

            try (PreparedStatement ps = conexion.prepareStatement("""
                    SELECT libro_id, plantel
                    FROM ejemplares_libro
                    GROUP BY libro_id, plantel
                    ORDER BY libro_id, plantel
                    """);
                 ResultSet rs = ps.executeQuery()) {
                Map<Integer, Set<String>> planteles = new LinkedHashMap<>();
                while (rs.next()) {
                    planteles.computeIfAbsent(rs.getInt("libro_id"), id -> new LinkedHashSet<>())
                            .add(rs.getString("plantel"));
                }
                return planteles;
            }
        } catch (SQLException e) {
            System.out.println("Error al listar planteles por libro: " + e.getMessage());
            return Map.of();
        }
    }

    public static void asegurarEstructuraYDatos(Connection conexion) throws SQLException {
        crearTabla(conexion);
        generarEjemplaresParaLibrosSinEjemplares(conexion);
        actualizarConteosLibros(conexion);
    }

    public static boolean existeTabla(Connection conexion) throws SQLException {
        try (ResultSet tablas = conexion.getMetaData().getTables(null, null, TABLA, null)) {
            if (tablas.next()) {
                return true;
            }
        }

        try (ResultSet tablas = conexion.getMetaData().getTables(null, null, TABLA.toUpperCase(), null)) {
            return tablas.next();
        }
    }

    public static void generarEjemplaresParaLibro(Connection conexion, int libroId) throws SQLException {
        crearTabla(conexion);

        try (PreparedStatement existe = conexion.prepareStatement("SELECT 1 FROM ejemplares_libro WHERE libro_id = ? LIMIT 1")) {
            existe.setInt(1, libroId);
            try (ResultSet rs = existe.executeQuery()) {
                if (rs.next()) {
                    return;
                }
            }
        }

        insertarEjemplaresLibro(conexion, libroId);
        actualizarConteosLibros(conexion);
    }

    private static void crearTabla(Connection conexion) throws SQLException {
        try (Statement statement = conexion.createStatement()) {
            statement.execute("""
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
                    )
                    """);
            statement.execute("CREATE INDEX IF NOT EXISTS idx_ejemplares_libro_libro_id ON ejemplares_libro (libro_id)");
            statement.execute("CREATE INDEX IF NOT EXISTS idx_ejemplares_libro_plantel ON ejemplares_libro (plantel)");
        }
    }

    private static void generarEjemplaresParaLibrosSinEjemplares(Connection conexion) throws SQLException {
        try (PreparedStatement ps = conexion.prepareStatement("""
                SELECT l.id
                FROM libros l
                WHERE NOT EXISTS (
                    SELECT 1
                    FROM ejemplares_libro e
                    WHERE e.libro_id = l.id
                )
                ORDER BY l.id
                """);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                insertarEjemplaresLibro(conexion, rs.getInt("id"));
            }
        }
    }

    private static void insertarEjemplaresLibro(Connection conexion, int libroId) throws SQLException {
        List<Integer> indicesPlanteles = seleccionarPlanteles(libroId);
        int numeroEjemplar = 1;

        try (PreparedStatement ps = conexion.prepareStatement("""
                INSERT INTO ejemplares_libro (libro_id, numero_ejemplar, tipo, estado, plantel, nota)
                VALUES (?, ?, ?, ?, ?, ?)
                ON CONFLICT (libro_id, numero_ejemplar) DO NOTHING
                """)) {
            for (int indicePlantel : indicesPlanteles) {
                insertarEjemplar(ps, libroId, numeroEjemplar++, TipoEjemplar.CONSULTA, PLANTELES[indicePlantel], "Solo consulta en biblioteca");
                insertarEjemplar(ps, libroId, numeroEjemplar++, TipoEjemplar.PRESTAMO, PLANTELES[indicePlantel], "Consulta y préstamo");
            }

            int prestamosExtra = Math.floorMod(libroId, 3);
            for (int extra = 0; extra < prestamosExtra; extra++) {
                int indicePlantel = indicesPlanteles.get(extra % indicesPlanteles.size());
                insertarEjemplar(ps, libroId, numeroEjemplar++, TipoEjemplar.PRESTAMO, PLANTELES[indicePlantel], "Consulta y préstamo");
            }
        }
    }

    private static List<Integer> seleccionarPlanteles(int libroId) {
        int primerPlantel = Math.floorMod(libroId - 1, PLANTELES.length);
        int segundoPlantel = Math.floorMod(primerPlantel + 2, PLANTELES.length);
        return List.of(primerPlantel, segundoPlantel);
    }

    private static void insertarEjemplar(
            PreparedStatement ps,
            int libroId,
            int numeroEjemplar,
            TipoEjemplar tipo,
            String plantel,
            String nota) throws SQLException {
        ps.setInt(1, libroId);
        ps.setInt(2, numeroEjemplar);
        ps.setString(3, tipo.name());
        ps.setString(4, EstadoLibro.DISPONIBLE.name());
        ps.setString(5, plantel);
        ps.setString(6, nota);
        ps.executeUpdate();
    }

    private static void actualizarConteosLibros(Connection conexion) throws SQLException {
        if (!tieneColumnasCatalogo(conexion)) {
            return;
        }

        try (Statement statement = conexion.createStatement()) {
            statement.executeUpdate("""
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
                    WHERE l.id = conteos.libro_id
                    """);
        }
    }

    private static boolean tieneColumnasCatalogo(Connection conexion) throws SQLException {
        return existeColumna(conexion, "ejemplares_totales")
                && existeColumna(conexion, "prestados")
                && existeColumna(conexion, "disponibles");
    }

    private static boolean existeColumna(Connection conexion, String columna) throws SQLException {
        try (ResultSet columnas = conexion.getMetaData().getColumns(null, null, "libros", columna)) {
            if (columnas.next()) {
                return true;
            }
        }

        try (ResultSet columnas = conexion.getMetaData().getColumns(null, null, "LIBROS", columna.toUpperCase())) {
            return columnas.next();
        }
    }

    
    private EjemplarLibro crearObjetoEjemplar(ResultSet rs) throws SQLException {
        return new EjemplarLibro(
                rs.getInt("id"),
                rs.getInt("libro_id"),
                rs.getInt("numero_ejemplar"),
                TipoEjemplar.valueOf(rs.getString("tipo")),
                EstadoLibro.valueOf(rs.getString("estado")),
                rs.getString("plantel"),
                rs.getString("nota")
        );
    }
*/
}
