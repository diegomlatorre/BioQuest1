package logica;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import modelo.Animal;
import modelo.CatalogoAnimales;
import modelo.Habitat;
import modelo.NivelAmenaza;

/**
 * Pruebas unitarias de la clase {@link Nivel}.
 *
 * @author Diego Mauricio Latorre
 * @author Miguel Yesid Hernández Gómez
 * @author Jhan Carlos López Cadena
 */
class NivelTest {

    /** Catálogo compartido para pruebas. */
    private CatalogoAnimales catalogo;

    /** Nivel 1 de ejemplo reiniciado antes de cada prueba. */
    private Nivel nivelUno;

    /**
     * Inicializa el catálogo y el nivel 1 antes de cada prueba.
     */
    @BeforeEach
    void preparar() {
        catalogo = new CatalogoAnimales();
        nivelUno = new Nivel(catalogo, 1);
    }

    /** El nivel 1 debe contener 5 animales, tipo SOLO_HABITAT y no estar completado al inicio. */
    @Test
    void nivelInicializaCorrectamente() {
        assertEquals(1, nivelUno.getNumeroNivel());
        assertEquals(Nivel.TipoNivel.SOLO_HABITAT, nivelUno.getTipoNivel());
        assertEquals(5, nivelUno.getAnimales().size());
        assertEquals(0, nivelUno.getIndiceActual());
        assertNotNull(nivelUno.getAnimalActual());
        assertFalse(nivelUno.isCompletado());
    }

    /** El nivel 4 debe tener tipo SOLO_AMENAZA y el nivel 5 HABITAT_Y_AMENAZA. */
    @Test
    void tiposDeNivelSegunNumero() {
        Nivel nivelCuatro = new Nivel(catalogo, 4);
        Nivel nivelCinco = new Nivel(catalogo, 5);

        assertEquals(Nivel.TipoNivel.SOLO_AMENAZA, nivelCuatro.getTipoNivel());
        assertEquals(Nivel.TipoNivel.HABITAT_Y_AMENAZA, nivelCinco.getTipoNivel());
    }

    /** Verificar respuesta debe evaluar hábitat en nivel 1 y amenaza en nivel 4. */
    @Test
    void verificarRespuestaRespetaTipoDeNivel() {
        Animal primero = nivelUno.getAnimalActual();
        assertTrue(nivelUno.verificarRespuesta(primero.getHabitat(), null));
        assertFalse(nivelUno.verificarRespuesta(Habitat.CARIBE, null));

        Nivel nivelCuatro = new Nivel(catalogo, 4);
        Animal primeroN4 = nivelCuatro.getAnimalActual();
        assertTrue(nivelCuatro.verificarRespuesta(Habitat.CARIBE, primeroN4.getNivelAmenaza()));
        assertFalse(nivelCuatro.verificarRespuesta(primeroN4.getHabitat(), NivelAmenaza.EN_PELIGRO_CRITICO));
    }

    /** Avanzar por los 5 animales debe marcar el nivel como completado. */
    @Test
    void avanzarTodosLosAnimalesCompletaElNivel() {
        for (int i = 0; i < 4; i++) {
            assertFalse(nivelUno.avanzarAnimal());
            assertEquals(i + 1, nivelUno.getIndiceActual());
        }
        assertTrue(nivelUno.avanzarAnimal());
        assertTrue(nivelUno.isCompletado());
        assertNull(nivelUno.getAnimalActual());

        nivelUno.reiniciar();
        assertFalse(nivelUno.isCompletado());
        assertEquals(0, nivelUno.getIndiceActual());
        assertNotNull(nivelUno.getAnimalActual());
    }

    /** Parámetros inválidos deben lanzar IllegalArgumentException. */
    @Test
    void parametrosInvalidosLanzanExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> new Nivel(null, 1));
        assertThrows(IllegalArgumentException.class, () -> new Nivel(0, Nivel.TipoNivel.SOLO_HABITAT, catalogo.getAnimalesDelNivel(1)));
    }
}
