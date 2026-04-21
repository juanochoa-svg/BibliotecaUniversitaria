package uso.proyectoconstsoftware.controller;

import java.io.IOException;
import java.net.URL;
import java.text.Normalizer;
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
import uso.proyectoconstsoftware.model.Libro;

public class InformacionLibrosController {

    private static final String VISTA_CATALOGO = "/uso/proyectoconstsoftware/view/VerCatalogo.fxml";
    private static final String RUTA_PORTADAS = "/uso/proyectoconstsoftware/images/portadas_catalogo/";
    private static final String PORTADA_PREDETERMINADA = "/uso/proyectoconstsoftware/images/img.book.png";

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
    private TableColumn<EjemplarFila, String> columnaEstadoEjemplar;

    @FXML
    private TableColumn<EjemplarFila, String> columnaNotaEjemplar;

    @FXML
    public void initialize() {
        columnaNumeroEjemplar.setCellValueFactory(new PropertyValueFactory<>("numero"));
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

        int ejemplaresTotales = Math.max(libro.getEjemplaresTotales(), 0);
        int prestados = Math.max(libro.getPrestados(), 0);
        int disponibles = Math.max(libro.getDisponibles(), 0);
        int retirados = Math.max(ejemplaresTotales - prestados - disponibles, 0);

        etiquetaTotalEjemplares.setText(String.valueOf(ejemplaresTotales));
        etiquetaSoloConsulta.setText("0");
        etiquetaDisponiblesPrestamo.setText(String.valueOf(disponibles));
        etiquetaPrestados.setText(String.valueOf(prestados));
        etiquetaRetirados.setText(String.valueOf(retirados));

        tablaEjemplares.setItems(FXCollections.observableArrayList(crearFilasEjemplares(ejemplaresTotales, disponibles, prestados)));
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

    private EjemplarFila[] crearFilasEjemplares(int ejemplaresTotales, int disponibles, int prestados) {
        EjemplarFila[] filas = new EjemplarFila[ejemplaresTotales];

        for (int i = 0; i < ejemplaresTotales; i++) {
            int numero = i + 1;
            String estado;
            String nota;

            if (numero <= prestados) {
                estado = "Prestado";
                nota = "En préstamo";
            } else if (numero <= prestados + disponibles) {
                estado = "Disponible";
                nota = "Préstamo disponible";
            } else {
                estado = "Retirado";
                nota = "No disponible";
            }

            filas[i] = new EjemplarFila(String.valueOf(numero), estado, nota);
        }

        return filas;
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
        private final SimpleStringProperty estado;
        private final SimpleStringProperty nota;

        public EjemplarFila(String numero, String estado, String nota) {
            this.numero = new SimpleStringProperty(numero);
            this.estado = new SimpleStringProperty(estado);
            this.nota = new SimpleStringProperty(nota);
        }

        public String getNumero() {
            return numero.get();
        }

        public String getEstado() {
            return estado.get();
        }

        public String getNota() {
            return nota.get();
        }
    }
}
