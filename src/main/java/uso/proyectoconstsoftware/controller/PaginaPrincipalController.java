package uso.proyectoconstsoftware.controller;

import java.io.IOException;
import java.net.URL;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;
import uso.proyectoconstsoftware.model.Libro;
import uso.proyectoconstsoftware.model.EjemplarLibro;
import uso.proyectoconstsoftware.model.estados.Planteles;
import uso.proyectoconstsoftware.repository.EjemplarLibroRepository;
import uso.proyectoconstsoftware.service.LibroService;

/**
 * Controla la página pública de consulta del catálogo.
 */
public class PaginaPrincipalController {

    private static final int LIBROS_POR_PAGINA = 8;
    private static final int COLUMNAS_MAXIMAS = 4;
    private static final double ANCHO_TARJETA = 168;
    private static final String VISTA_INFORMACION_LIBROS = "/uso/proyectoconstsoftware/view/InformacionLibros.fxml";
    private static final String RUTA_PORTADAS = "/uso/proyectoconstsoftware/images/portadas_catalogo/";
    private static final String PORTADA_PREDETERMINADA = "/uso/proyectoconstsoftware/images/img.book.png";
    private static final Map<String, URL> PORTADAS_POR_PREFIJO = new HashMap<>();
    private static final Map<String, Image> CACHE_IMAGENES = new HashMap<>();
    private static boolean indicePortadasInicializado;

    private final LibroService libroService = new LibroService();
    private final EjemplarLibroRepository ejemplarLibroRepository = new EjemplarLibroRepository();
    private final List<Libro> librosCatalogo = new ArrayList<>();
    private final List<Libro> librosFiltrados = new ArrayList<>();
    private Map<Integer, Set<String>> plantelesPorLibro = Map.of();

    private int paginaActual;

    @FXML
    private StackPane cuadro1;

    @FXML
    private StackPane contenedorPrincipal;

    @FXML
    private GridPane catalogoGrid;

    @FXML
    private FlowPane paginacion;

    /**
     * Imagen decorativa principal de la portada.
     */
    @FXML
    private ImageView imagen;

    @FXML
    private ComboBox<String> menu1;

    @FXML
    private ComboBox<String> menu2;

    @FXML
    private ComboBox<String> comboAutor;

    @FXML
    private ComboBox<String> comboEstado;

    @FXML
    private TextField barraTexto;

    /**
     * Llena los menús, carga el catálogo real y pinta la primera página.
     */
    @FXML
    public void initialize() {
        menu1.getItems().setAll("Título", "Autor");
        menu1.getSelectionModel().select("Título");
        menu2.getItems().setAll(
                "Todas",
                "San Lorenzo Tezonco",
                "Cuautepec",
                "Centro Histórico",
                "Del Valle",
                "Casa Libertad"
        );
        menu2.getSelectionModel().select("Todas");
        comboEstado.getItems().setAll("Todos", "Disponible", "No disponible");
        comboEstado.getSelectionModel().select("Todos");

        imagen.setFitWidth(148);
        catalogoGrid.setAlignment(Pos.TOP_CENTER);
        catalogoGrid.widthProperty().addListener((observable, anterior, actual) -> {
            if (!librosFiltrados.isEmpty()) {
                mostrarPagina();
            }
        });
        cargarLibros();
        configurarFiltros();
        aplicarFiltros();
    }

    private void cargarLibros() {
        librosCatalogo.clear();
        librosCatalogo.addAll(libroService.listarTodos());
        plantelesPorLibro = cargarPlantelesPorLibro(librosCatalogo);
        comboAutor.getItems().setAll("Todos");
        librosCatalogo.stream()
                .map(Libro::getAutor)
                .filter(autor -> autor != null && !autor.isBlank())
                .distinct()
                .sorted()
                .forEach(comboAutor.getItems()::add);
        comboAutor.getSelectionModel().select("Todos");
    }

    private void configurarFiltros() {
        barraTexto.setOnAction(event -> buscar());
        comboAutor.setOnAction(event -> aplicarFiltros());
        comboEstado.setOnAction(event -> aplicarFiltros());
        menu2.setOnAction(event -> aplicarFiltros());
    }

    @FXML
    private void buscar() {
        aplicarFiltros();
    }

    private void aplicarFiltros() {
        String texto = textoNormalizado(barraTexto.getText());
        String criterio = menu1.getValue();
        String autorSeleccionado = comboAutor.getValue();
        String estadoSeleccionado = comboEstado.getValue();
        String bibliotecaSeleccionada = menu2.getValue();

        librosFiltrados.clear();
        for (Libro libro : librosCatalogo) {
            if (!coincideBusqueda(libro, criterio, texto)) {
                continue;
            }

            if (autorSeleccionado != null && !"Todos".equals(autorSeleccionado) && !autorSeleccionado.equals(libro.getAutor())) {
                continue;
            }

            if ("Disponible".equals(estadoSeleccionado) && libro.getNumeroDeEjemplaresDisponiblesParaPrestamo() <= 0) {
                continue;
            }

            if ("No disponible".equals(estadoSeleccionado) && libro.getNumeroDeEjemplaresDisponiblesParaPrestamo() > 0) {
                continue;
            }

            if (bibliotecaSeleccionada != null
                    && !"Todas".equals(bibliotecaSeleccionada)
                    && !libroEstaEnBiblioteca(libro, bibliotecaSeleccionada)) {
                continue;
            }

            librosFiltrados.add(libro);
        }

        paginaActual = 0;
        mostrarPagina();
    }

    private boolean coincideBusqueda(Libro libro, String criterio, String texto) {
        if (texto.isBlank()) {
            return true;
        }

        if ("Autor".equals(criterio)) {
            return textoNormalizado(libro.getAutor()).contains(texto);
        }

        return textoNormalizado(libro.getTitulo()).contains(texto);
    }

    private boolean libroEstaEnBiblioteca(Libro libro, String biblioteca) {
        return plantelesPorLibro.getOrDefault(libro.getId(), Set.of())
                .stream()
                .anyMatch(plantel -> textoNormalizado(plantel).contains(textoNormalizado(biblioteca)));
    }

    private Map<Integer, Set<String>> cargarPlantelesPorLibro(List<Libro> libros) {
        Map<Integer, Set<String>> planteles = new HashMap<>();
        for (Libro libro : libros) {
            for (EjemplarLibro ejemplar : ejemplarLibroRepository.verListaDeEjemplares(libro.getId())) {
                planteles.computeIfAbsent(libro.getId(), id -> new HashSet<>())
                        .add(ejemplar.getPlantel().name());
            }
        }
        return planteles;
    }

    private void mostrarPagina() {
        catalogoGrid.getChildren().clear();

        if (librosFiltrados.isEmpty()) {
            Label mensaje = new Label("No se encontraron libros con esos filtros.");
            mensaje.setStyle("-fx-text-fill: #336683; -fx-font-size: 16px; -fx-font-weight: bold;");
            catalogoGrid.add(mensaje, 0, 0);
            paginacion.getChildren().clear();
            return;
        }

        int inicio = paginaActual * LIBROS_POR_PAGINA;
        int fin = Math.min(inicio + LIBROS_POR_PAGINA, librosFiltrados.size());
        int columnas = calcularColumnasCatalogo();

        for (int indice = inicio; indice < fin; indice++) {
            Libro libro = librosFiltrados.get(indice);
            int posicion = indice - inicio;
            catalogoGrid.add(crearTarjetaLibro(libro), posicion % columnas, posicion / columnas);
        }

        actualizarPaginacion();
    }

    private int calcularColumnasCatalogo() {
        double anchoDisponible = catalogoGrid.getWidth() > 0 ? catalogoGrid.getWidth() : catalogoGrid.getPrefWidth();
        int columnas = (int) Math.floor(anchoDisponible / ANCHO_TARJETA);
        return Math.max(1, Math.min(COLUMNAS_MAXIMAS, columnas));
    }

    private VBox crearTarjetaLibro(Libro libro) {
        ImageView portada = new ImageView(cargarPortada(libro));
        portada.setFitHeight(106);
        portada.setFitWidth(86);
        portada.setPreserveRatio(true);
        portada.setPickOnBounds(true);
        StackPane marcoPortada = new StackPane(portada);
        marcoPortada.setAlignment(Pos.CENTER);
        marcoPortada.setPrefSize(104, 106);
        marcoPortada.setMinSize(104, 106);
        marcoPortada.setMaxSize(104, 106);

        Label titulo = new Label(valor(libro.getTitulo()));
        titulo.getStyleClass().add("book-card-title");
        titulo.setWrapText(true);
        titulo.setTextAlignment(TextAlignment.CENTER);
        titulo.setAlignment(Pos.CENTER);
        titulo.setMaxWidth(140);
        titulo.setPrefHeight(34);

        Label autor = new Label(valor(libro.getAutor()));
        autor.getStyleClass().add("book-card-author");
        autor.setWrapText(true);
        autor.setTextAlignment(TextAlignment.CENTER);
        autor.setAlignment(Pos.CENTER);
        autor.setMaxWidth(140);
        autor.setPrefHeight(24);

        Button disponibilidad = new Button(String.format(
                "Disponibles %d de %d",
                libro.getNumeroDeEjemplaresDisponiblesParaPrestamo(),
                libro.getNumeroDeEjemplaresTotales()
        ));
        disponibilidad.getStyleClass().add(
                libro.getNumeroDeEjemplaresDisponiblesParaPrestamo() > 0 ? "accent-button" : "danger-button"
        );
        disponibilidad.setPrefWidth(180);
        disponibilidad.setPrefHeight(25);
        //disponibilidad.setDisable(true);

        Button detalles = new Button("Ver Detalles");
        detalles.getStyleClass().add("accent-button");
        detalles.setPrefWidth(180);
        detalles.setPrefHeight(25);
        detalles.setOnAction(event -> mostrarDetalles(libro));

        Region separador = new Region();
        VBox.setVgrow(separador, Priority.ALWAYS);

        VBox tarjeta = new VBox(4, marcoPortada, titulo, autor, separador, disponibilidad, detalles);
        tarjeta.getStyleClass().add("book-card");
        tarjeta.setAlignment(Pos.TOP_CENTER);
        tarjeta.setPrefSize(158, 218);
        tarjeta.setMinSize(158, 218);
        tarjeta.setMaxSize(158, 218);
        tarjeta.setPadding(new Insets(8, 2, 8, 2));
        GridPane.setHgrow(tarjeta, Priority.NEVER);
        GridPane.setVgrow(tarjeta, Priority.NEVER);
        return tarjeta;
    }

    private void actualizarPaginacion() {
        paginacion.getChildren().clear();
        int totalPaginas = (int) Math.ceil((double) librosFiltrados.size() / LIBROS_POR_PAGINA);

        for (int pagina = 0; pagina < totalPaginas; pagina++) {
            int paginaDestino = pagina;
            Button boton = new Button(String.valueOf(pagina + 1));
            boton.getStyleClass().add(pagina == paginaActual ? "pagination-button-active" : "pagination-button");
            boton.setMinSize(42, 30);
            boton.setPrefSize(42, 30);
            boton.setOnAction(event -> {
                paginaActual = paginaDestino;
                mostrarPagina();
            });
            paginacion.getChildren().add(boton);
        }
    }

    private void mostrarDetalles(Libro libro) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(VISTA_INFORMACION_LIBROS));
            Parent vista = loader.load();
            InformacionLibrosController controller = loader.getController();
            Parent catalogo = contenedorPrincipal.getChildren().isEmpty() ? null : (Parent) contenedorPrincipal.getChildren().get(0);

            controller.mostrarRetirados(false);
            controller.setAccionRegresar(() -> {
                if (catalogo != null) {
                    contenedorPrincipal.getChildren().setAll(catalogo);
                }
                mostrarPagina();
            });
            controller.mostrarLibro(libro);
            contenedorPrincipal.getChildren().setAll(vista);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Abre la vista de inicio de sesión conservando la hoja de estilos principal.
     */
    @FXML
    private void cambiarVentana(ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("/uso/proyectoconstsoftware/view/IniciarSesion.fxml"));

        Scene escena = new Scene(root, 1000, 700);
        escena.getStylesheets().add(
                getClass().getResource("/uso/proyectoconstsoftware/css/estilos.css").toExternalForm()
        );

        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.setScene(escena);
        stage.setMinWidth(760);
        stage.setTitle("Inicio de sesión");
        stage.show();
    }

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

    private URL buscarPortadaPorRuta(Libro libro) {
        String rutaPortada = libro.getRutaPortada();
        if (rutaPortada == null || rutaPortada.isBlank()) {
            return null;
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

    private String valor(String texto) {
        return texto == null || texto.isBlank() ? "Sin información" : texto;
    }

    private String textoNormalizado(String texto) {
        return Normalizer.normalize(texto == null ? "" : texto, Normalizer.Form.NFKD)
                .replaceAll("\\p{M}", "")
                .toLowerCase();
    }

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
}
