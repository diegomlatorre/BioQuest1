package modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Pruebas unitarias de la clase {@link Animal}.
 */
class AnimalTest {

    /** Animal de ejemplo que se crea de nuevo antes de cada prueba. */
    private Animal oso;

    /**
     * Prepara un oso de anteojos andino y vulnerable antes de cada prueba.
     */
    @BeforeEach
    void preparar() {
        oso = new Animal("Oso de anteojos", Habitat.ANDINA, NivelAmenaza.VULNERABLE,
                "Único oso de Suramérica.", "oso.png");
    }

    /** El constructor debe guardar correctamente los datos recibidos. */
    @Test
    void constructorGuardaLosDatos() {
        assertEquals("Oso de anteojos", oso.getNombre());
        assertEquals(Habitat.ANDINA, oso.getHabitat());
        assertEquals(NivelAmenaza.VULNERABLE, oso.getNivelAmenaza());
    }

    /** Un hábitat igual al del animal debe aceptarse como correcto. */
    @Test
    void habitatCorrectoDevuelveTrue() {
        assertTrue(oso.esHabitatCorrecto(Habitat.ANDINA));
    }

    /** Un hábitat distinto al del animal debe rechazarse. */
    @Test
    void habitatIncorrectoDevuelveFalse() {
        assertFalse(oso.esHabitatCorrecto(Habitat.CARIBE));
    }

    /** Un nivel de amenaza igual al del animal debe aceptarse como correcto. */
    @Test
    void amenazaCorrectaDevuelveTrue() {
        assertTrue(oso.esAmenazaCorrecta(NivelAmenaza.VULNERABLE));
    }

    /** Un nivel de amenaza distinto al del animal debe rechazarse. */
    @Test
    void amenazaIncorrectaDevuelveFalse() {
        assertFalse(oso.esAmenazaCorrecta(NivelAmenaza.EN_PELIGRO));
    }

    /** Un nombre vacío no debe permitir crear el animal. */
    @Test
    void nombreVacioLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> new Animal("  ", Habitat.ANDINA, NivelAmenaza.VULNERABLE, "d", "i.png"));
    }

    /** Un hábitat nulo no debe permitir crear el animal. */
    @Test
    void habitatNuloLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> new Animal("Oso", null, NivelAmenaza.VULNERABLE, "d", "i.png"));
    }
}