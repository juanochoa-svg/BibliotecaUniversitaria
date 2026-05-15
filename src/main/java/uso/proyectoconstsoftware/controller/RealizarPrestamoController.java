package uso.proyectoconstsoftware.controller;

import java.time.LocalDate;
import java.util.Optional;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import uso.proyectoconstsoftware.model.EjemplarLibro;
import uso.proyectoconstsoftware.model.Libro;
import uso.proyectoconstsoftware.model.Prestamo;
import uso.proyectoconstsoftware.model.UsuarioBiblioteca;
import uso.proyectoconstsoftware.model.estados.EstadoLibro;
import uso.proyectoconstsoftware.model.estados.EstadoPrestamo;
import uso.proyectoconstsoftware.model.estados.TipoEjemplar;
import uso.proyectoconstsoftware.model.universidad.EstudianteUniversidad;
import uso.proyectoconstsoftware.repository.EjemplarLibroRepository;
import uso.proyectoconstsoftware.repository.LibroRepository;
import uso.proyectoconstsoftware.repository.UsuarioRepository;
import uso.proyectoconstsoftware.repository.universidad.EstudianteRepository;
import uso.proyectoconstsoftware.service.PrestamoService;

public class RealizarPrestamoController {
    @FXML
    private TextField campoMatricula;
    @FXML
    private TextField campoLibroId;
    @FXML
    private TextField campoNumeroEjemplar;
    @FXML
    private Button botonRegistrarPrestamo;
    @FXML
    private Label etiquetaMensaje;
    @FXML
    private Label etiquetaUsuarioId;
    @FXML
    private Label etiquetaNombre;
    @FXML
    private Label etiquetaApellidoPaterno;
    @FXML
    private Label etiquetaApellidoMaterno;
    @FXML
    private Label etiquetaMatricula;
    @FXML
    private Label etiquetaEstadoUsuario;
    @FXML
    private Label etiquetaPrestamosActivos;
    @FXML
    private Label etiquetaSancion;
    @FXML
    private Label etiquetaLibroId;
    @FXML
    private Label etiquetaTitulo;
    @FXML
    private Label etiquetaAutor;
    @FXML
    private Label etiquetaEdicion;
    @FXML
    private Label etiquetaAnio;
    @FXML
    private Label etiquetaLugar;
    @FXML
    private Label etiquetaEjemplar;

    private final UsuarioRepository usuarioRepository = new UsuarioRepository();
    private final EstudianteRepository estudianteRepository = new EstudianteRepository();
    private final LibroRepository libroRepository = new LibroRepository();
    private final EjemplarLibroRepository ejemplarLibroRepository = new EjemplarLibroRepository();
    private final PrestamoService prestamoService = new PrestamoService();

    private UsuarioBiblioteca usuarioSeleccionado;
    private Libro libroSeleccionado;
    private EjemplarLibro ejemplarSeleccionado;

    @FXML
    private void initialize() {
        limpiarDatosUsuario();
        limpiarDatosLibro();
        actualizarBotonRegistrar();
    }

    @FXML
    private void buscarUsuario() {
        usuarioSeleccionado = null;
        limpiarDatosUsuario();

        String matricula = campoMatricula.getText() == null ? "" : campoMatricula.getText().trim();
        if (matricula.isBlank()) {
            etiquetaMensaje.setText("Ingresa una matricula.");
            actualizarBotonRegistrar();
            return;
        }

        Optional<UsuarioBiblioteca> usuario = usuarioRepository.buscarPorMatricula(matricula);
        Optional<EstudianteUniversidad> estudiante = estudianteRepository.buscarPorMatricula(matricula);

        if (estudiante.isPresent()) {
            mostrarDatosEstudiante(estudiante.get());
        }

        if (usuario.isEmpty()) {
            etiquetaEstadoUsuario.setText("Estado: No registrado en biblioteca");
            etiquetaMensaje.setText("El estudiante no esta registrado como usuario de biblioteca.");
            actualizarBotonRegistrar();
            return;
        }

        usuarioSeleccionado = usuario.get();
        etiquetaUsuarioId.setText("ID: " + usuarioSeleccionado.getIdUsuarioBiblioteca());
        etiquetaEstadoUsuario.setText("Estado: Registrado");
        etiquetaPrestamosActivos.setText(
                "Prestamos Activos: "
                + prestamoService.listarPrestamosActivosDeUnUsuario(usuarioSeleccionado.getIdUsuarioBiblioteca()).size()
        );
        etiquetaSancion.setText("Sancion: Sin sancion registrada");
        etiquetaMensaje.setText("Usuario seleccionado.");
        actualizarBotonRegistrar();
    }

    @FXML
    private void buscarLibro() {
        libroSeleccionado = null;
        ejemplarSeleccionado = null;
        limpiarDatosLibro();

        Integer libroId = leerEntero(campoLibroId.getText());
        Integer numeroEjemplar = leerEntero(campoNumeroEjemplar.getText());

        if (libroId == null || numeroEjemplar == null) {
            etiquetaMensaje.setText("Ingresa un ID de libro y numero de ejemplar validos.");
            actualizarBotonRegistrar();
            return;
        }

        Libro libro = libroRepository.buscarPorId(libroId);
        if (libro == null) {
            etiquetaMensaje.setText("No existe un libro con ese ID.");
            actualizarBotonRegistrar();
            return;
        }

        libroSeleccionado = libro;
        etiquetaLibroId.setText("ID: " + libro.getId());
        etiquetaTitulo.setText("Titulo: " + libro.getTitulo());
        etiquetaAutor.setText("Autor: " + libro.getAutor());
        etiquetaEdicion.setText("Edicion: " + libro.getEdicion());
        etiquetaAnio.setText("Anio: " + libro.getAnio());
        etiquetaLugar.setText("Lugar: " + libro.getLugar());

        for (EjemplarLibro ejemplar : ejemplarLibroRepository.verListaDeEjemplares(libroId)) {
            if (ejemplar.getNumeroEjemplar() == numeroEjemplar) {
                ejemplarSeleccionado = ejemplar;
                break;
            }
        }

        if (ejemplarSeleccionado == null) {
            etiquetaEjemplar.setText("Ejemplar: No encontrado");
            etiquetaMensaje.setText("No existe ese ejemplar para el libro seleccionado.");
            actualizarBotonRegistrar();
            return;
        }

        etiquetaEjemplar.setText(
                "Ejemplar: " + ejemplarSeleccionado.getNumeroEjemplar()
                + " | " + ejemplarSeleccionado.getTipo()
                + " | " + ejemplarSeleccionado.getEstado()
        );

        if (ejemplarSeleccionado.getTipo() != TipoEjemplar.PRESTAMO) {
            etiquetaMensaje.setText("El ejemplar es de consulta y no se puede prestar.");
        } else if (ejemplarSeleccionado.getEstado() != EstadoLibro.DISPONIBLE) {
            etiquetaMensaje.setText("El ejemplar no esta disponible para prestamo.");
        } else {
            etiquetaMensaje.setText("Libro y ejemplar seleccionados.");
        }

        actualizarBotonRegistrar();
    }

    @FXML
    private void registrarPrestamo() {
        if (!puedeRegistrarPrestamo()) {
            actualizarBotonRegistrar();
            return;
        }

        LocalDate hoy = LocalDate.now();
        Prestamo prestamo = new Prestamo(
                0,
                usuarioSeleccionado.getIdUsuarioBiblioteca(),
                libroSeleccionado.getId(),
                ejemplarSeleccionado.getNumeroEjemplar(),
                hoy,
                hoy.plusDays(7),
                null,
                EstadoPrestamo.ACTIVO
        );

        if (!prestamoService.registrarPrestamo(prestamo)) {
            mostrarAlerta(Alert.AlertType.ERROR, "No fue posible registrar el prestamo.");
            return;
        }

        ejemplarSeleccionado.registrarPrestamo();
        ejemplarLibroRepository.modificarEstadoEjemplar(ejemplarSeleccionado.getId(), ejemplarSeleccionado.getEstado());
        mostrarAlerta(Alert.AlertType.INFORMATION, "Prestamo registrado correctamente.");
        buscarUsuario();
        buscarLibro();
    }

    private void mostrarDatosEstudiante(EstudianteUniversidad estudiante) {
        etiquetaNombre.setText("Nombre(s): " + estudiante.getNombre());
        etiquetaApellidoPaterno.setText("Apellido Paterno: " + estudiante.getApellidoPaterno());
        etiquetaApellidoMaterno.setText("Apellido Materno: " + estudiante.getApellidoMaterno());
        etiquetaMatricula.setText("Matricula: " + estudiante.getMatricula());
    }

    private void limpiarDatosUsuario() {
        etiquetaUsuarioId.setText("ID:");
        etiquetaNombre.setText("Nombre(s):");
        etiquetaApellidoPaterno.setText("Apellido Paterno:");
        etiquetaApellidoMaterno.setText("Apellido Materno:");
        etiquetaMatricula.setText("Matricula:");
        etiquetaEstadoUsuario.setText("Estado:");
        etiquetaPrestamosActivos.setText("Prestamos Activos:");
        etiquetaSancion.setText("Sancion:");
    }

    private void limpiarDatosLibro() {
        etiquetaLibroId.setText("ID:");
        etiquetaTitulo.setText("Titulo:");
        etiquetaAutor.setText("Autor:");
        etiquetaEdicion.setText("Edicion:");
        etiquetaAnio.setText("Anio:");
        etiquetaLugar.setText("Lugar:");
        etiquetaEjemplar.setText("Ejemplar:");
    }

    private Integer leerEntero(String texto) {
        if (texto == null || texto.trim().isBlank()) {
            return null;
        }

        try {
            return Integer.valueOf(texto.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private boolean puedeRegistrarPrestamo() {
        return usuarioSeleccionado != null
                && libroSeleccionado != null
                && ejemplarSeleccionado != null
                && ejemplarSeleccionado.getTipo() == TipoEjemplar.PRESTAMO
                && ejemplarSeleccionado.getEstado() == EstadoLibro.DISPONIBLE;
    }

    private void actualizarBotonRegistrar() {
        boolean visible = puedeRegistrarPrestamo();
        botonRegistrarPrestamo.setVisible(visible);
        botonRegistrarPrestamo.setManaged(visible);
    }

    private void mostrarAlerta(Alert.AlertType tipo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
