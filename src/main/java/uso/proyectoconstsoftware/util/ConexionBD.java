package uso.proyectoconstsoftware.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Utilidad base para crear conexiones JDBC usando la configuracion del proyecto.
 */
public class ConexionBD {

    // El archivo en resources permite definir una configuración local por defecto.
    private static final String ARCHIVO_CONFIGURACION = "database.properties";
    private static final Properties PROPIEDADES = cargarPropiedades();

    // Evita crear objetos de esta clase.
    /**
     * Crea una instancia de ConexionBD con los datos proporcionados.
     */
    private ConexionBD() {
    }

    /**
     * Obtiene el dato solicitado.
     *
     * @param claveUrl valor de claveUrl usado por la operacion.
     * @param claveEntornoUrl valor de claveEntornoUrl usado por la operacion.
     * @param claveUsuario valor de claveUsuario usado por la operacion.
     * @param claveEntornoUsuario valor de claveEntornoUsuario usado por la operacion.
     * @param clavePassword valor de clavePassword usado por la operacion.
     * @param claveEntornoPassword valor de claveEntornoPassword usado por la operacion.
     * @param urlPorDefecto valor de urlPorDefecto usado por la operacion.
     *
     * @return resultado de la operacion.
     *
     * @throws SQLException si ocurre una condicion invalida durante la operacion.
     */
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

    /**
     * Carga la informacion necesaria para continuar el flujo.
     *
     * @return resultado de la operacion.
     */
    private static Properties cargarPropiedades() {
        Properties propiedades = new Properties();

        // Si el archivo no existe, la clase sigue funcionando con variables de entorno o propiedades del sistema.
        try (InputStream input = ConexionBD.class.getClassLoader().getResourceAsStream(ARCHIVO_CONFIGURACION)) {
            if (input != null) {
                propiedades.load(input);
            }
        } catch (IOException e) {
            throw new IllegalStateException("No fue posible cargar " + ARCHIVO_CONFIGURACION, e);
        }

        return propiedades;
    }

    /**
     * Obtiene el dato solicitado.
     *
     * @param clavePropiedad valor de clavePropiedad usado por la operacion.
     * @param claveEntorno valor de claveEntorno usado por la operacion.
     * @param valorPorDefecto valor de valorPorDefecto usado por la operacion.
     *
     * @return texto resultante.
     */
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

        // Si no encuentra valores configurados, se devuelve el valor por defecto.
        return valorPorDefecto;
    }
}
