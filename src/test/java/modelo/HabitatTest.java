package modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/**
 * Pruebas unitarias del enum {@link Habitat}.
 */
class HabitatTest {

    /** El nombre visible de la región Pacífica debe llevar tilde. */
    @Test
    void pacificaTieneNombreVisibleConTilde() {
        assertEquals("Pacífica", Habitat.PACIFICA.getNombreVisible());
    }
    /** El nombre visible de la región Orinoquía debe llevar tilde. */
    @Test
    void orinoquiaTieneNombreVisibleConTilde() {
        assertEquals("Orinoquía", Habitat.ORINOQUIA.getNombreVisible());
    }

    /** El enum debe tener exactamente 5 regiones. */
    @Test
    void hayCincoRegiones() {
        assertEquals(5, Habitat.values().length);
    }
    
    /** El nombre de la región andina debe mostrarse correctamente. */
    @Test
    void andinaTieneNombreVisible() {
        assertEquals("Andina", Habitat.ANDINA.getNombreVisible());
    }
}