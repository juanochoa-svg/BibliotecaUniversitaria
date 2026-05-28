package uso.proyectoconstsoftware.controller;

import java.io.IOException;
import java.io.File;
import java.net.URL;
import java.text.Normalizer;
import java.util.HashMap;
import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import uso.proyectoconstsoftware.model.EjemplarLibro;
import uso.proyectoconstsoftware.model.estados.EstadoLibro;
import uso.proyectoconstsoftware.model.Libro;
import uso.proyectoconstsoftware.model.estados.Planteles;
import uso.proyectoconstsoftware.model.estados.TipoEjemplar;
import uso.proyectoconstsoftware.repository.EjemplarLibroRepository;
import uso.proyectoconstsoftware.service.LibroService;

/**
 * Controlador JavaFX de la vista asociada a InformacionLibrosController.
 */
public class InformacionLibrosController {

    private static final String VISTA_CATALOGO = "/uso/proyectoconstsoftware/view/VerCatalogo.fxml";
    private static final String RUTA_PORTADAS = "/uso/proyectoconstsoftware/images/portadas_catalogo/";
    private static final String PORTADA_PREDETERMINADA = "/uso/proyectoconstsoftware/images/img.book.png";
    private static final java.util.Map<String, URL> PORTADAS_POR_PREFIJO = new HashMap<>();
    private static final java.util.Map<String, Image> CACHE_IMAGENES = new HashMap<>();
    private static boolean indicePortadasInicializado;

    private final EjemplarLibroRepository ejemplarLibroRepository = new EjemplarLibroRepository();
    private final LibroService libroService = new LibroService();

    private StackPane contenedorVista;
    private Runnable accionRegresar;
    private Libro libroActual;
    private boolean modoAdministrador;

    @FXML
    private ImageView imagenPortada;
    
    @FXML
    private Button botonCambiarPortada;

    @FXML
    private Button botonEditarInformacion;

    @FXML
    private Button botonAgregarEjemplar;

    @FXML
    private Label etiquetaTitulo;

    @FXML
    private Label etiquetaId;

    @FXML
    private Label etiquetaAutor;

    @FXML
    private Label etiquetaAnio;

    @FXML
    private Label etiquetaEdicion;

    @FXML
    private Label etiquetaLugar;

    @FXML
    private Label etiquetaTotalEjemplares;

    @FXML
    private Label etiquetaSoloConsulta;

    @FXML
    private Label etiquetaDisponiblesPrestamo;

    @FXML
    private Label etiquetaPrestados;

    @FXML
    private Label etiquetaRetiradosTitulo;

    @FXML
    private Label etiquetaRetirados;

    @FXML
    private TableView<EjemplarFila> tablaEjemplares;

    @FXML
    private TableColumn<EjemplarFila, String> columnaNumeroEjemplar;

    @FXML
    private TableColumn<EjemplarFila, String> columnaTipoEjemplar;

    @FXML
    private TableColumn<EjemplarFila, String> columnaPlantelEjemplar;

    @FXML
    private TableColumn<EjemplarFila, String> columnaEstadoEjemplar;

    @FXML
    private TableColumn<EjemplarFila, String> columnaNotaEjemplar;

    /**
     * Inicializa los controles y datos de la vista despues de cargar el FXML.
     */
    @FXML
    public void initialize() {
        columnaNumeroEjemplar.setCellValueFactory(new PropertyValueFactory<>("numero"));
        columnaTipoEjemplar.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        columnaPlantelEjemplar.setCellValueFactory(new PropertyValueFactory<>("plantel"));
        columnaEstadoEjemplar.setCellValueFactory(new PropertyValueFactory<>("estado"));
        columnaNotaEjemplar.setCellValueFactory(new PropertyValueFactory<>("nota"));
        configurarMenuEjemplares();
    }

    /**
     * Actualiza el valor de contenedorVista.
     *
     * @param contenedorVista valor de contenedorVista usado por la operacion.
     */
    public void setContenedorVista(StackPane contenedorVista) {
        this.contenedorVista = contenedorVista;
    }

    /**
     * Actualiza el valor de accionRegresar.
     *
     * @param accionRegresar valor de accionRegresar usado por la operacion.
     */
    public void setAccionRegresar(Runnable accionRegresar) {
        this.accionRegresar = accionRegresar;
    }

    /**
     * Muestra informacion o una vista al usuario.
     *
     * @param mostrar valor de mostrar usado por la operacion.
     */
    public void mostrarRetirados(boolean mostrar) {
        etiquetaRetiradosTitulo.setVisible(mostrar);
        etiquetaRetiradosTitulo.setManaged(mostrar);
        etiquetaRetirados.setVisible(mostrar);
        etiquetaRetirados.setManaged(mostrar);
    }

    /**
     * Actualiza el valor de modoAdministrador.
     *
     * @param modoAdministrador valor de modoAdministrador usado por la operacion.
     */
    public void setModoAdministrador(boolean modoAdministrador) {
        this.modoAdministrador = modoAdministrador;
        actualizarAccionesAdministrador();
    }

    /**
     * Muestra informacion o una vista al usuario.
     *
     * @param libro libro usado por la operacion.
     */
    public void mostrarLibro(Libro libro) {
        this.libroActual = libro;
        etiquetaId.setText(String.valueOf(libro.getId()));
        etiquetaTitulo.setText(valor(libro.getTitulo()));
        etiquetaAutor.setText(valor(libro.getAutor()));
        etiquetaAnio.setText(valor(libro.getAnio()));
        etiquetaEdicion.setText(valor(libro.getEdicion()));
        etiquetaLugar.setText(valor(libro.getLugar()));

        List<EjemplarLibro> ejemplares = ejemplarLibroRepository.verListaDeEjemplares(libro.getId());
        int ejemplaresTotales = ejemplares.size();
        long soloConsulta = ejemplares.stream()
                .filter(ejemplar -> ejemplar.getTipo() == TipoEjemplar.CONSULTA)
                .filter(ejemplar -> ejemplar.getEstado() == EstadoLibro.DISPONIBLE)
                .count();
        long prestados = ejemplares.stream()
                .filter(ejemplar -> ejemplar.getEstado() == EstadoLibro.PRESTADO)
                .count();
        long disponibles = ejemplares.stream()
                .filter(ejemplar -> ejemplar.getTipo() == TipoEjemplar.PRESTAMO)
                .filter(ejemplar -> ejemplar.getEstado() == EstadoLibro.DISPONIBLE)
                .count();
        long retirados = ejemplares.stream()
                .filter(ejemplar -> ejemplar.getEstado() == EstadoLibro.NO_DISPONIBLE)
                .count();

        etiquetaTotalEjemplares.setText(String.valueOf(ejemplaresTotales));
        etiquetaSoloConsulta.setText(String.valueOf(soloConsulta));
        etiquetaDisponiblesPrestamo.setText(String.valueOf(disponibles));
        etiquetaPrestados.setText(String.valueOf(prestados));
        etiquetaRetirados.setText(String.valueOf(retirados));

        tablaEjemplares.setItems(FXCollections.observableArrayList(crearFilasEjemplares(ejemplares)));
        imagenPortada.setImage(cargarPortada(libro));
        actualizarAccionesAdministrador();
    }

    /**
     * Ejecuta la accion asociada a este metodo.
     */
    @FXML
    private void regresarCatalogo() {
        if (accionRegresar != null) {
            accionRegresar.run();
            return;
        }

        if (contenedorVista == null) {
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(VISTA_CATALOGO));
            Parent vista = loader.load();
            Object controller = loader.getController();
            if (controller instanceof VerCatalogoController verCatalogoController) {
                verCatalogoController.setModoAdministrador(modoAdministrador);
            }
            contenedorVista.getChildren().setAll(vista);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Cambia el estado o la vista solicitada.
     */
    @FXML
    private void cambiarPortada() {
        if (!modoAdministrador || libroActual == null) {
            return;
        }

        FileChooser selector = new FileChooser();
        selector.setTitle("Seleccionar portada");
        selector.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Imagenes", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.webp")
        );

        Window ventana = imagenPortada.getScene() == null ? null : imagenPortada.getScene().getWindow();
        File archivo = selector.showOpenDialog(ventana);
        if (archivo == null) {
            return;
        }

        boolean actualizado = libroService.actualizarLibro(
                libroActual.getId(),
                libroActual.getTitulo(),
                libroActual.getAutor(),
                libroActual.getAnio(),
                libroActual.getEdicion(),
                libroActual.getLugar(),
                archivo.toURI().toString()
        );

        if (!actualizado) {
            mostrarAlerta(Alert.AlertType.ERROR, "No fue posible cambiar la portada.");
            return;
        }

        libroActual.setRutaPortada(archivo.toURI().toString());
        imagenPortada.setImage(new Image(archivo.toURI().toString(), true));
    }

    /**
     * Actualiza la informacion del registro indicado.
     */
    @FXML
    private void editarInformacion() {
        if (!modoAdministrador || libroActual == null) {
            return;
        }

        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.setTitle("Editar información");
        dialogo.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField campoTitulo = new TextField(libroActual.getTitulo());
        TextField campoAutor = new TextField(libroActual.getAutor());
        TextField campoAnio = new TextField(libroActual.getAnio());
        TextField campoEdicion = new TextField(libroActual.getEdicion());
        TextField campoLugar = new TextField(libroActual.getLugar());

        GridPane formulario = new GridPane();
        formulario.setHgap(10);
        formulario.setVgap(10);
        formulario.addRow(0, new Label("Titulo:"), campoTitulo);
        formulario.addRow(1, new Label("Autor:"), campoAutor);
        formulario.addRow(2, new Label("Anio:"), campoAnio);
        formulario.addRow(3, new Label("Edicion:"), campoEdicion);
        formulario.addRow(4, new Label("Lugar:"), campoLugar);
        dialogo.getDialogPane().setContent(formulario);

        dialogo.showAndWait()
                .filter(respuesta -> respuesta == ButtonType.OK)
                .ifPresent(respuesta -> guardarInformacionEditada(
                        campoTitulo.getText(),
                        campoAutor.getText(),
                        campoAnio.getText(),
                        campoEdicion.getText(),
                        campoLugar.getText()
                ));
    }

    /**
     * Agrega el elemento indicado.
     */
    @FXML
    private void agregarEjemplar() {
        if (!modoAdministrador || libroActual == null) {
            return;
        }

        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.setTitle("Agregar ejemplar");
        dialogo.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        ComboBox<TipoEjemplar> comboTipo = new ComboBox<>(FXCollections.observableArrayList(TipoEjemplar.values()));
        comboTipo.getSelectionModel().select(TipoEjemplar.PRESTAMO);
        ComboBox<Planteles> comboPlantel = new ComboBox<>(FXCollections.observableArrayList(Planteles.values()));
        comboPlantel.getSelectionModel().select(obtenerPlantelLibro());
        TextField campoNota = new TextField();
        campoNota.setPromptText("Nota opcional");

        GridPane formulario = new GridPane();
        formulario.setHgap(10);
        formulario.setVgap(10);
        formulario.addRow(0, new Label("Tipo de ejemplar:"), comboTipo);
        formulario.addRow(1, new Label("Plantel:"), comboPlantel);
        formulario.addRow(2, new Label("Nota:"), campoNota);
        dialogo.getDialogPane().setContent(formulario);

        dialogo.showAndWait()
                .filter(respuesta -> respuesta == ButtonType.OK)
                .ifPresent(respuesta -> guardarNuevoEjemplar(
                        comboTipo.getValue(),
                        comboPlantel.getValue(),
                        campoNota.getText()
                ));
    }

    /**
     * Construye un objeto a partir de los datos recibidos.
     *
     * @param ejemplares valor de ejemplares usado por la operacion.
     *
     * @return lista de resultados encontrados; puede estar vacia.
     */
    private List<EjemplarFila> crearFilasEjemplares(List<EjemplarLibro> ejemplares) {
        return ejemplares.stream()
                .map(ejemplar -> new EjemplarFila(
                        ejemplar.getId(),
                        String.valueOf(ejemplar.getNumeroEjemplar()),
                        ejemplar.getTipo(),
                        textoTipo(ejemplar.getTipo()),
                        ejemplar.getPlantel(),
                        valor(ejemplar.getPlantel().name()),
                        textoEstado(ejemplar.getEstado()),
                        valor(ejemplar.getNota())
                ))
                .toList();
    }

    /**
     * Carga la informacion necesaria para continuar el flujo.
     *
     * @param libro libro usado por la operacion.
     *
     * @return resultado de la operacion.
     */
    private Image cargarPortada(Libro libro) {
        URL portada = buscarPortadaCatalogo(libro);
        if (portada == null) {
            portada = getClass().getResource(PORTADA_PREDETERMINADA);
        }

        if (portada == null) {
            return null;
        }

        String clave = portada.toExternalForm();
        Image imagenCacheada = CACHE_IMAGENES.get(clave);
        if (imagenCacheada != null) {
            return imagenCacheada;
        }

        Image imagen = new Image(clave, true);
        CACHE_IMAGENES.put(clave, imagen);
        return imagen;
    }

    /**
     * Busca registros que coincidan con el criterio indicado.
     *
     * @param libro libro usado por la operacion.
     *
     * @return resultado de la operacion.
     */
    private URL buscarPortadaCatalogo(Libro libro) {
        URL portadaPorRuta = buscarPortadaPorRuta(libro);
        if (portadaPorRuta != null) {
            return portadaPorRuta;
        }

        if (libro.getId() <= 0) {
            return null;
        }

        String nombrePortada = String.format("%03d-%s.jpg", libro.getId(), normalizarNombre(libro.getTitulo()));
        URL recurso = getClass().getResource(RUTA_PORTADAS + nombrePortada);
        if (recurso != null) {
            return recurso;
        }

        inicializarIndicePortadas();
        String prefijo = String.format("%03d-", libro.getId());
        return PORTADAS_POR_PREFIJO.get(prefijo);
    }

    /**
     * Busca registros que coincidan con el criterio indicado.
     *
     * @param libro libro usado por la operacion.
     *
     * @return resultado de la operacion.
     */
    private URL buscarPortadaPorRuta(Libro libro) {
        String rutaPortada = libro.getRutaPortada();
        if (rutaPortada == null || rutaPortada.isBlank()) {
            return null;
        }

        try {
            if (rutaPortada.startsWith("file:")) {
                return java.net.URI.create(rutaPortada).toURL();
            }

            File archivo = new File(rutaPortada);
            if (archivo.exists()) {
                return archivo.toURI().toURL();
            }
        } catch (Exception ignored) {
        }

        URL recurso = getClass().getResource(rutaPortada);
        if (recurso != null) {
            return recurso;
        }

        int indiceNombre = rutaPortada.lastIndexOf('/');
        String nombreArchivo = indiceNombre >= 0 ? rutaPortada.substring(indiceNombre + 1) : rutaPortada;
        if (nombreArchivo.isBlank()) {
            return null;
        }

        return getClass().getResource(RUTA_PORTADAS + nombreArchivo);
    }

    /**
     * Ejecuta la accion asociada a este metodo.
     */
    private void inicializarIndicePortadas() {
        if (indicePortadasInicializado) {
            return;
        }

        URL directorio = getClass().getResource(RUTA_PORTADAS);
        if (directorio == null || !"file".equals(directorio.getProtocol())) {
            indicePortadasInicializado = true;
            return;
        }

        try {
            java.nio.file.Path carpeta = java.nio.file.Path.of(directorio.toURI());
            try (java.util.stream.Stream<java.nio.file.Path> archivos = java.nio.file.Files.list(carpeta)) {
                archivos.forEach(archivo -> {
                    String nombre = archivo.getFileName().toString();
                    if (nombre.length() < 4) {
                        return;
                    }
                    String prefijo = nombre.substring(0, 4);
                    try {
                        PORTADAS_POR_PREFIJO.putIfAbsent(prefijo, archivo.toUri().toURL());
                    } catch (java.net.MalformedURLException ignored) {
                    }
                });
            }
        } catch (Exception e) {
            // La vista puede seguir usando la portada predeterminada.
        } finally {
            indicePortadasInicializado = true;
        }
    }

    /**
     * Ejecuta la accion asociada a este metodo.
     *
     * @param texto texto usado como criterio de busqueda.
     *
     * @return texto resultante.
     */
    private String valor(String texto) {
        return texto == null || texto.isBlank() ? "Sin información" : texto;
    }

    /**
     * Ejecuta la accion asociada a este metodo.
     *
     * @param tipo tipo de ejemplar.
     *
     * @return texto resultante.
     */
    private String textoTipo(TipoEjemplar tipo) {
        if (tipo == TipoEjemplar.CONSULTA) {
            return "Consulta";
        }

        return "Préstamo";
    }

    /**
     * Ejecuta la accion asociada a este metodo.
     *
     * @param estado estado que se aplicara o consultara.
     *
     * @return texto resultante.
     */
    private String textoEstado(EstadoLibro estado) {
        if (estado == EstadoLibro.PRESTADO) {
            return "Prestado";
        }

        if (estado == EstadoLibro.NO_DISPONIBLE) {
            return "Retirado";
        }

        return "Disponible";
    }

    /**
     * Normaliza el texto para comparaciones consistentes.
     *
     * @param texto texto usado como criterio de busqueda.
     *
     * @return texto resultante.
     */
    private String normalizarNombre(String texto) {
        String normalizado = Normalizer.normalize(valor(texto), Normalizer.Form.NFKD)
                .replaceAll("\\p{M}", "")
                .toLowerCase()
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-+|-+$)", "");

        if (normalizado.length() > 90) {
            return normalizado.substring(0, 90);
        }

        return normalizado.isBlank() ? "libro" : normalizado;
    }

    /**
     * Actualiza la informacion indicada.
     */
    private void actualizarAccionesAdministrador() {
        if (botonCambiarPortada == null || botonEditarInformacion == null || botonAgregarEjemplar == null) {
            return;
        }

        botonCambiarPortada.setVisible(modoAdministrador);
        botonCambiarPortada.setManaged(modoAdministrador);
        botonEditarInformacion.setVisible(modoAdministrador);
        botonEditarInformacion.setManaged(modoAdministrador);
        botonAgregarEjemplar.setVisible(modoAdministrador);
        botonAgregarEjemplar.setManaged(modoAdministrador);
    }

    /**
     * Guarda el registro indicado en la base de datos.
     *
     * @param titulo titulo del libro.
     * @param autor autor del libro.
     * @param anio anio de publicacion.
     * @param edicion edicion del libro.
     * @param lugar lugar de publicacion.
     */
    private void guardarInformacionEditada(
            String titulo,
            String autor,
            String anio,
            String edicion,
            String lugar
    ) {
        boolean actualizado = libroService.actualizarLibro(
                libroActual.getId(),
                titulo,
                autor,
                anio,
                edicion,
                lugar,
                libroActual.getRutaPortada()
        );

        if (!actualizado) {
            mostrarAlerta(Alert.AlertType.ERROR, "No fue posible editar la informacion del libro.");
            return;
        }

        Libro libroActualizado = libroService.buscarLibroPorId(libroActual.getId());
        if (libroActualizado != null) {
            mostrarLibro(libroActualizado);
        }
    }

    /**
     * Guarda el registro indicado en la base de datos.
     *
     * @param tipo tipo de ejemplar.
     * @param plantel plantel universitario asociado.
     * @param nota nota descriptiva del ejemplar.
     */
    private void guardarNuevoEjemplar(TipoEjemplar tipo, Planteles plantel, String nota) {
        List<EjemplarLibro> ejemplares = ejemplarLibroRepository.verListaDeEjemplares(libroActual.getId());
        int numeroEjemplar = ejemplares.stream()
                .mapToInt(EjemplarLibro::getNumeroEjemplar)
                .max()
                .orElse(0) + 1;

        EjemplarLibro nuevoEjemplar = new EjemplarLibro(
                0,
                libroActual.getId(),
                numeroEjemplar,
                tipo,
                EstadoLibro.DISPONIBLE,
                plantel,
                nota == null || nota.isBlank() ? null : nota.trim()
        );

        if (!ejemplarLibroRepository.agregarEjemplar(nuevoEjemplar)) {
            mostrarAlerta(Alert.AlertType.ERROR, "No fue posible agregar el ejemplar.");
            return;
        }

        mostrarLibro(libroActual);
    }

    /**
     * Obtiene el dato solicitado.
     *
     * @return resultado de la operacion.
     */
    private Planteles obtenerPlantelLibro() {
        String lugar = libroActual.getLugar();
        if (lugar != null) {
            String normalizado = normalizarNombre(lugar).replace("-", "_").toUpperCase();
            for (Planteles plantel : Planteles.values()) {
                if (plantel.name().equals(normalizado)) {
                    return plantel;
                }
            }
        }

        return Planteles.CENTRO_HISTORICO;
    }

    /**
     * Muestra informacion o una vista al usuario.
     *
     * @param tipo tipo de ejemplar.
     * @param mensaje mensaje mostrado al usuario.
     */
    private void mostrarAlerta(Alert.AlertType tipo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    /**
     * Configura controles, listeners o dependencias de la vista.
     */
    private void configurarMenuEjemplares() {
        tablaEjemplares.setRowFactory(tabla -> {
            TableRow<EjemplarFila> fila = new TableRow<>();
            MenuItem opcionEliminar = new MenuItem("Eliminar ejemplar");
            MenuItem opcionEditar = new MenuItem("Editar ejemplar");
            ContextMenu menu = new ContextMenu(opcionEliminar, opcionEditar);

            opcionEliminar.setOnAction(event -> eliminarEjemplar(fila.getItem()));
            opcionEditar.setOnAction(event -> editarEjemplar(fila.getItem()));

            fila.setOnContextMenuRequested(event -> {
                if (!modoAdministrador || fila.isEmpty()) {
                    return;
                }

                menu.show(fila, event.getScreenX(), event.getScreenY());
                event.consume();
            });

            return fila;
        });
    }

    /**
     * Elimina el registro indicado.
     *
     * @param fila valor de fila usado por la operacion.
     */
    private void eliminarEjemplar(EjemplarFila fila) {
        if (fila == null) {
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setHeaderText(null);
        confirmacion.setContentText("¿Estás seguro que quieres eliminar este ejemplar?");
        ButtonType aceptar = new ButtonType("Aceptar", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelar = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        confirmacion.getButtonTypes().setAll(aceptar, cancelar);
        confirmacion.showAndWait()
                .filter(respuesta -> respuesta == aceptar)
                .ifPresent(respuesta -> {
                    if (!ejemplarLibroRepository.eliminarEjemplar(fila.getId())) {
                        mostrarAlerta(Alert.AlertType.ERROR, "No fue posible eliminar el ejemplar.");
                        return;
                    }

                    mostrarLibro(libroActual);
                });
    }

    /**
     * Actualiza la informacion del registro indicado.
     *
     * @param fila valor de fila usado por la operacion.
     */
    private void editarEjemplar(EjemplarFila fila) {
        if (fila == null) {
            return;
        }

        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.setTitle("Editar ejemplar");
        dialogo.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        ComboBox<TipoEjemplar> comboTipo = new ComboBox<>(FXCollections.observableArrayList(TipoEjemplar.values()));
        comboTipo.getSelectionModel().select(fila.getTipoEjemplar());
        ComboBox<Planteles> comboPlantel = new ComboBox<>(FXCollections.observableArrayList(Planteles.values()));
        comboPlantel.getSelectionModel().select(fila.getPlantelEjemplar());
        TextField campoNota = new TextField("Sin información".equals(fila.getNota()) ? "" : fila.getNota());
        campoNota.setPromptText("Nota opcional");

        GridPane formulario = new GridPane();
        formulario.setHgap(10);
        formulario.setVgap(10);
        formulario.addRow(0, new Label("Tipo de ejemplar:"), comboTipo);
        formulario.addRow(1, new Label("Plantel:"), comboPlantel);
        formulario.addRow(2, new Label("Nota:"), campoNota);
        dialogo.getDialogPane().setContent(formulario);

        dialogo.showAndWait()
                .filter(respuesta -> respuesta == ButtonType.OK)
                .ifPresent(respuesta -> {
                    String nota = campoNota.getText() == null || campoNota.getText().isBlank()
                            ? null
                            : campoNota.getText().trim();

                    if (!ejemplarLibroRepository.editarEjemplar(
                            fila.getId(),
                            comboTipo.getValue(),
                            comboPlantel.getValue(),
                            nota
                    )) {
                        mostrarAlerta(Alert.AlertType.ERROR, "No fue posible editar el ejemplar.");
                        return;
                    }

                    mostrarLibro(libroActual);
                });
    }

    public static class EjemplarFila {
        private final int id;
        private final SimpleStringProperty numero;
        private final TipoEjemplar tipoEjemplar;
        private final SimpleStringProperty tipo;
        private final Planteles plantelEjemplar;
        private final SimpleStringProperty plantel;
        private final SimpleStringProperty estado;
        private final SimpleStringProperty nota;

        /**
         * Crea una instancia de EjemplarFila con los datos proporcionados.
         *
         * @param id identificador del registro.
         * @param numero valor de numero usado por la operacion.
         * @param tipoEjemplar valor de tipoEjemplar usado por la operacion.
         * @param tipo tipo de ejemplar.
         * @param plantelEjemplar valor de plantelEjemplar usado por la operacion.
         * @param plantel plantel universitario asociado.
         * @param estado estado que se aplicara o consultara.
         * @param nota nota descriptiva del ejemplar.
         */
        public EjemplarFila(
                int id,
                String numero,
                TipoEjemplar tipoEjemplar,
                String tipo,
                Planteles plantelEjemplar,
                String plantel,
                String estado,
                String nota
        ) {
            this.id = id;
            this.numero = new SimpleStringProperty(numero);
            this.tipoEjemplar = tipoEjemplar;
            this.tipo = new SimpleStringProperty(tipo);
            this.plantelEjemplar = plantelEjemplar;
            this.plantel = new SimpleStringProperty(plantel);
            this.estado = new SimpleStringProperty(estado);
            this.nota = new SimpleStringProperty(nota);
        }

        /**
         * Obtiene el valor de id.
         *
         * @return valor numerico solicitado.
         */
        public int getId() {
            return id;
        }

        /**
         * Obtiene el valor de numero.
         *
         * @return texto resultante.
         */
        public String getNumero() {
            return numero.get();
        }

        /**
         * Obtiene el valor de tipoEjemplar.
         *
         * @return resultado de la operacion.
         */
        public TipoEjemplar getTipoEjemplar() {
            return tipoEjemplar;
        }

        /**
         * Obtiene el valor de tipo.
         *
         * @return texto resultante.
         */
        public String getTipo() {
            return tipo.get();
        }

        /**
         * Obtiene el valor de plantelEjemplar.
         *
         * @return resultado de la operacion.
         */
        public Planteles getPlantelEjemplar() {
            return plantelEjemplar;
        }

        /**
         * Obtiene el valor de plantel.
         *
         * @return texto resultante.
         */
        public String getPlantel() {
            return plantel.get();
        }

        /**
         * Obtiene el valor de estado.
         *
         * @return texto resultante.
         */
        public String getEstado() {
            return estado.get();
        }

        /**
         * Obtiene el valor de nota.
         *
         * @return texto resultante.
         */
        public String getNota() {
            return nota.get();
        }
    }
}
