package uso.proyectoconstsoftware.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uso.proyectoconstsoftware.model.Libro;
import uso.proyectoconstsoftware.repository.LibroRepository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LibroServiceTest {

    @Mock
    private LibroRepository libroRepository;

    @InjectMocks
    private LibroService libroService;

    @Test
    void registrarLibroRetornaFalseSiTituloEsNulo() {
        boolean resultado = libroService.registrarLibro(null, "Autor", "2024", "1ra", "CDMX");

        assertFalse(resultado);
        verifyNoInteractions(libroRepository);
    }

    @Test
    void registrarLibroRetornaFalseSiAutorEsVacio() {
        boolean resultado = libroService.registrarLibro("Titulo", "   ", "2024", "1ra", "CDMX");

        assertFalse(resultado);
        verifyNoInteractions(libroRepository);
    }

    @Test
    void registrarLibroGuardaCuandoLosDatosSonValidos() {
        when(libroRepository.guardarLibro(any(Libro.class))).thenReturn(true);

        boolean resultado = libroService.registrarLibro("Clean Code", "Robert Martin", "2008", "1ra", "USA");

        assertTrue(resultado);

        ArgumentCaptor<Libro> captor = ArgumentCaptor.forClass(Libro.class);
        verify(libroRepository).guardarLibro(captor.capture());

        Libro libroGuardado = captor.getValue();
        assertEquals("Clean Code", libroGuardado.getTitulo());
        assertEquals("Robert Martin", libroGuardado.getAutor());
        assertEquals("2008", libroGuardado.getAnio());
        assertEquals("1ra", libroGuardado.getEdicion());
        assertEquals("USA", libroGuardado.getLugar());
    }

    @Test
    void obtenerLibroPorIdRetornaNullSiIdNoEsValido() {
        Libro resultado = libroService.obtenerLibroPorId(0);

        assertNull(resultado);
        verifyNoInteractions(libroRepository);
    }

    @Test
    void actualizarLibroRetornaFalseSiIdNoEsValido() {
        boolean resultado = libroService.actualizarLibro(0, "Titulo", "Autor", "2024", "1ra", "CDMX");

        assertFalse(resultado);
        verifyNoInteractions(libroRepository);
    }

    @Test
    void eliminarLibroRetornaFalseSiIdNoEsValido() {
        boolean resultado = libroService.eliminarLibro(-1);

        assertFalse(resultado);
        verifyNoInteractions(libroRepository);
    }
}
