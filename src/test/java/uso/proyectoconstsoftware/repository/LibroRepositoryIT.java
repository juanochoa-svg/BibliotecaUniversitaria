package uso.proyectoconstsoftware.repository;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import uso.proyectoconstsoftware.model.Libro;
import uso.proyectoconstsoftware.util.ConexionBibliotecaBD;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LibroRepositoryIT {

    private static final String CLAVE_URL = "test.db.url";
    private static final String CLAVE_USUARIO = "test.db.user";
    private static final String CLAVE_PASSWORD = "test.db.password";

    private final LibroRepository libroRepository = new LibroRepository();

    @BeforeAll
    static void configurarEntornoDePrueba() throws SQLException {
        String url = System.getProperty(CLAVE_URL);
        String usuario = System.getProperty(CLAVE_USUARIO);
        String password = System.getProperty(CLAVE_PASSWORD);

        Assumptions.assumeTrue(
                url != null && !url.isBlank() && usuario != null && !usuario.isBlank(),
                "Define -Dtest.db.url, -Dtest.db.user y opcionalmente -Dtest.db.password para correr las pruebas de integracion."
        );

        System.setProperty("db.url", url);
        System.setProperty("db.user", usuario);
        System.setProperty("db.password", password == null ? "" : password);

        try (Connection conexion = ConexionBibliotecaBD.obtenerConexion();
             Statement statement = conexion.createStatement()) {
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS libros (
                        id SERIAL PRIMARY KEY,
                        titulo VARCHAR(255) NOT NULL,
                        autor VARCHAR(255) NOT NULL,
                        anio VARCHAR(50),
                        edicion VARCHAR(50),
                        lugar VARCHAR(255),
                        ruta_portada VARCHAR(500),
                        ejemplares_totales INTEGER NOT NULL DEFAULT 0,
                        ejemplares_prestados INTEGER NOT NULL DEFAULT 0,
                        ejemplares_disponibles INTEGER NOT NULL DEFAULT 0
                    )
                    """);
        }
    }

    @AfterEach
    void limpiarTabla() throws SQLException {
        try (Connection conexion = ConexionBibliotecaBD.obtenerConexion();
             Statement statement = conexion.createStatement()) {
            statement.executeUpdate("TRUNCATE TABLE libros RESTART IDENTITY");
        }
    }

    @Test
    void guardarYBuscarPorIdPersistenElLibro() {
        Libro libro = new Libro("Domain-Driven Design", "Eric Evans", "2003", "1ra", "Boston");

        boolean guardado = libroRepository.guardarLibro(libro);

        assertTrue(guardado);
        assertTrue(libro.getId() > 0);

        Libro libroRecuperado = libroRepository.buscarPorId(libro.getId());

        assertNotNull(libroRecuperado);
        assertEquals("Domain-Driven Design", libroRecuperado.getTitulo());
        assertEquals("Eric Evans", libroRecuperado.getAutor());
    }

    @Test
    void listarActualizarYEliminarOperanSobreLaBase() {
        Libro libro = new Libro("Refactoring", "Martin Fowler", "1999", "1ra", "Boston");
        assertTrue(libroRepository.guardarLibro(libro));

        List<Libro> libros = libroRepository.listarTodos();
        assertEquals(1, libros.size());

        Libro libroActualizado = new Libro(libro.getId(), "Refactoring", "Martin Fowler", "2018", "2da", "Boston");
        assertTrue(libroRepository.editarLibro(libroActualizado, libroActualizado.getId()));

        Libro recuperado = libroRepository.buscarPorId(libro.getId());
        assertNotNull(recuperado);
        assertEquals("2018", recuperado.getAnio());
        assertEquals("2da", recuperado.getEdicion());

        assertTrue(libroRepository.eliminarLibro(libro.getId()));
        assertTrue(libroRepository.listarTodos().isEmpty());
    }
}
