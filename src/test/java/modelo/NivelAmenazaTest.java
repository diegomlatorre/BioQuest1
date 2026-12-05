package modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/**
 * Pruebas unitarias del enum {@link NivelAmenaza}.
 */
class NivelAmenazaTest {

    /** El nombre visible de En peligro crítico debe llevar tilde. */
    @Test
    void enPeligroCriticoTieneNombreVisibleConTilde() {
        assertEquals("En peligro crítico", NivelAmenaza.EN_PELIGRO_CRITICO.getNombreVisible());
    }

    /** El enum debe tener exactamente 5 categorías. */
    @Test
    void hayCincoCategorias() {
        assertEquals(5, NivelAmenaza.values().length);
    }
    
    /** El nombre visible de PREOCUPACION_MENOR debe ser "Preocupación menor "*/
    @Test
    void preocupacionMenorTieneNombreVisibleConTilde() {
    	assertEquals("Preocupación menor", NivelAmenaza.PREOCUPACION_MENOR.getNombreVisible());
    }
}

