package uso.proyectoconstsoftware.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class ConexionBD {

    // El archivo en resources permite definir una configuración local por defecto.
    private static final String ARCHIVO_CONFIGURACION = "database.properties";
    private static final String URL_POR_DEFECTO = "jdbc:postgresql://localhost:5432/biblioteca";
    private static final Properties PROPIEDADES = cargarPropiedades();

    private ConexionBD() {
    }

    public static Connection obtenerConexion() throws SQLException {
        return obtenerConexion("db.url", "DB_URL", "db.user", "DB_USER", "db.password", "DB_PASSWORD", URL_POR_DEFECTO);
    }

    public static Connection obtenerConexion(
            String claveUrl,
            String claveEntornoUrl,
            String claveUsuario,
            String claveEntornoUsuario,
            String clavePassword,
            String claveEntornoPassword,
            String urlPorDefecto
    ) throws SQLException {
        // La prioridad es: propiedades del sistema, variables de entorno y luego archivo local.
        String url = obtenerConfiguracion(claveUrl, claveEntornoUrl, urlPorDefecto);
        String usuario = obtenerConfiguracion(claveUsuario, claveEntornoUsuario, "");
        String password = obtenerConfiguracion(clavePassword, claveEntornoPassword, "");

        if (usuario.isBlank()) {
            throw new SQLException("Falta configurar el usuario de la base de datos.");
        }

        DriverManager.registerDriver(new org.postgresql.Driver());

        Properties propiedadesConexion = new Properties();
        propiedadesConexion.setProperty("user", usuario);
        propiedadesConexion.setProperty("password", password);

        return DriverManager.getConnection(url, propiedadesConexion);
    }

    private static Properties cargarPropiedades() {
        Properties propiedades = new Properties();

        // Si el archivo no existe, la clase sigue funcionando con variables de entorno o system properties.
        try (InputStream input = ConexionBD.class.getClassLoader().getResourceAsStream(ARCHIVO_CONFIGURACION)) {
            if (input != null) {
                propiedades.load(input);
            }
        } catch (IOException e) {
            throw new IllegalStateException("No fue posible cargar " + ARCHIVO_CONFIGURACION, e);
        }

        return propiedades;
    }

    private static String obtenerConfiguracion(String clavePropiedad, String claveEntorno, String valorPorDefecto) {
        String valorSistema = System.getProperty(clavePropiedad);
        if (valorSistema != null && !valorSistema.isBlank()) {
            return valorSistema;
        }

        String valorEntorno = System.getenv(claveEntorno);
        if (valorEntorno != null && !valorEntorno.isBlank()) {
            return valorEntorno;
        }

        String valorArchivo = PROPIEDADES.getProperty(clavePropiedad);
        if (valorArchivo != null && !valorArchivo.isBlank()) {
            return valorArchivo;
        }

        return valorPorDefecto;
    }
}
