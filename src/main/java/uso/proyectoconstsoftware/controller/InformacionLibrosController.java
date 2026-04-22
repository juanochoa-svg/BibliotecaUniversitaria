package uso.proyectoconstsoftware.controller;

import java.io.IOException;
import java.net.URL;
import java.text.Normalizer;
import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import uso.proyectoconstsoftware.model.EjemplarLibro;
import uso.proyectoconstsoftware.model.EstadoLibro;
import uso.proyectoconstsoftware.model.Libro;
import uso.proyectoconstsoftware.model.TipoEjemplar;
import uso.proyectoconstsoftware.repository.EjemplarLibroRepository;

public class InformacionLibrosController {

    private static final String VISTA_CATALOGO = "/uso/proyectoconstsoftware/view/VerCatalogo.fxml";
    private static final String RUTA_PORTADAS = "/uso/proyectoconstsoftware/images/portadas_catalogo/";
    private static final String PORTADA_PREDETERMINADA = "/uso/proyectoconstsoftware/images/img.book.png";

    private final EjemplarLibroRepository ejemplarLibroRepository = new EjemplarLibroRepository();

    private StackPane contenedorVista;
    private Runnable accionRegresar;

    @FXML
    private ImageView imagenPortada;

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

    @FXML
    public void initialize() {
        columnaNumeroEjemplar.setCellValueFactory(new PropertyValueFactory<>("numero"));
        columnaTipoEjemplar.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        columnaPlantelEjemplar.setCellValueFactory(new PropertyValueFactory<>("plantel"));
        columnaEstadoEjemplar.setCellValueFactory(new PropertyValueFactory<>("estado"));
        columnaNotaEjemplar.setCellValueFactory(new PropertyValueFactory<>("nota"));
    }

    public void setContenedorVista(StackPane contenedorVista) {
        this.contenedorVista = contenedorVista;
    }

    public void setAccionRegresar(Runnable accionRegresar) {
        this.accionRegresar = accionRegresar;
    }

    public void mostrarRetirados(boolean mostrar) {
        etiquetaRetiradosTitulo.setVisible(mostrar);
        etiquetaRetiradosTitulo.setManaged(mostrar);
        etiquetaRetirados.setVisible(mostrar);
        etiquetaRetirados.setManaged(mostrar);
    }

    public void mostrarLibro(Libro libro) {
        etiquetaId.setText(String.valueOf(libro.getId()));
        etiquetaTitulo.setText(valor(libro.getTitulo()));
        etiquetaAutor.setText(valor(libro.getAutor()));
        etiquetaAnio.setText(valor(libro.getAnio()));
        etiquetaEdicion.setText(valor(libro.getEdicion()));
        etiquetaLugar.setText(valor(libro.getLugar()));

        List<EjemplarLibro> ejemplares = ejemplarLibroRepository.listarPorLibroId(libro.getId());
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
    }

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
            Parent vista = FXMLLoader.load(getClass().getResource(VISTA_CATALOGO));
            contenedorVista.getChildren().setAll(vista);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private List<EjemplarFila> crearFilasEjemplares(List<EjemplarLibro> ejemplares) {
        return ejemplares.stream()
                .map(ejemplar -> new EjemplarFila(
                        String.valueOf(ejemplar.getNumeroEjemplar()),
                        textoTipo(ejemplar.getTipo()),
                        valor(ejemplar.getPlantel()),
                        textoEstado(ejemplar.getEstado()),
                        valor(ejemplar.getNota())
                ))
                .toList();
    }

    private Image cargarPortada(Libro libro) {
        URL portada = buscarPortadaCatalogo(libro);
        if (portada == null) {
            portada = getClass().getResource(PORTADA_PREDETERMINADA);
        }

        return portada == null ? null : new Image(portada.toExternalForm());
    }

    private URL buscarPortadaCatalogo(Libro libro) {
        if (libro.getId() <= 0) {
            return null;
        }

        String nombrePortada = String.format("%03d-%s.jpg", libro.getId(), normalizarNombre(libro.getTitulo()));
        URL recurso = getClass().getResource(RUTA_PORTADAS + nombrePortada);
        if (recurso != null) {
            return recurso;
        }

        String prefijo = String.format("%03d-", libro.getId());
        URL directorio = getClass().getResource(RUTA_PORTADAS);
        if (directorio == null || !"file".equals(directorio.getProtocol())) {
            return null;
        }

        try {
            java.nio.file.Path carpeta = java.nio.file.Path.of(directorio.toURI());
            try (java.util.stream.Stream<java.nio.file.Path> archivos = java.nio.file.Files.list(carpeta)) {
                return archivos
                        .filter(archivo -> archivo.getFileName().toString().startsWith(prefijo))
                        .findFirst()
                        .map(archivo -> {
                            try {
                                return archivo.toUri().toURL();
                            } catch (java.net.MalformedURLException e) {
                                return null;
                            }
                        })
                        .orElse(null);
            }
        } catch (Exception e) {
            return null;
        }
    }

    private String valor(String texto) {
        return texto == null || texto.isBlank() ? "Sin información" : texto;
    }

    private String textoTipo(TipoEjemplar tipo) {
        if (tipo == TipoEjemplar.CONSULTA) {
            return "Consulta";
        }

        return "Préstamo";
    }

    private String textoEstado(EstadoLibro estado) {
        if (estado == EstadoLibro.PRESTADO) {
            return "Prestado";
        }

        if (estado == EstadoLibro.NO_DISPONIBLE) {
            return "Retirado";
        }

        return "Disponible";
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

    public static class EjemplarFila {
        private final SimpleStringProperty numero;
        private final SimpleStringProperty tipo;
        private final SimpleStringProperty plantel;
        private final SimpleStringProperty estado;
        private final SimpleStringProperty nota;

        public EjemplarFila(String numero, String tipo, String plantel, String estado, String nota) {
            this.numero = new SimpleStringProperty(numero);
            this.tipo = new SimpleStringProperty(tipo);
            this.plantel = new SimpleStringProperty(plantel);
            this.estado = new SimpleStringProperty(estado);
            this.nota = new SimpleStringProperty(nota);
        }

        public String getNumero() {
            return numero.get();
        }

        public String getTipo() {
            return tipo.get();
        }

        public String getPlantel() {
            return plantel.get();
        }

        public String getEstado() {
            return estado.get();
        }

        public String getNota() {
            return nota.get();
        }
    }
}
