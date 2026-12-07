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
import modelo.Habitat;
import modelo.NivelAmenaza;

/**
 * Pruebas unitarias de la clase {@link GestorJuego}.
 *
 * @author Diego Mauricio Latorre
 * @author Miguel Yesid Hernández Gómez
 * @author Jhan Carlos López Cadena
 */
class GestorJuegoTest {

    /** Gestor de juego reiniciado antes de cada prueba. */
    private GestorJuego gestor;

    /**
     * Prepara una partida nueva antes de cada prueba.
     */
    @BeforeEach
    void preparar() {
        gestor = new GestorJuego();
    }

    /** La partida debe iniciar en nivel 1, con 3 corazones, 0 puntos y primer animal activo. */
    @Test
    void iniciaConEstadoInicialCorrecto() {
        assertEquals(1, gestor.getNivelActual());
        assertEquals(0, gestor.getIndiceAnimalActual());
        assertEquals(3, gestor.getVidasRestantes());
        assertEquals(0, gestor.getPuntajeTotal());
        assertFalse(gestor.isGameOver());
        assertFalse(gestor.isJuegoCompletado());
        assertNotNull(gestor.getAnimalActual());
    }

    /** Acertar el hábitat en nivel 1 debe sumar puntos y avanzar al siguiente animal. */
    @Test
    void aciertoSumaPuntosYAvanzaAnimal() {
        Animal actual = gestor.getAnimalActual();
        ResultadoValidacion res = gestor.verificarRespuesta(actual.getHabitat(), null, 0.0);

        assertTrue(res.isAcierto());
        assertEquals(200, res.getPuntosObtenidos());
        assertEquals(200, gestor.getPuntajeTotal());
        assertEquals(1, gestor.getIndiceAnimalActual());
        assertTrue(res.getMensaje().contains("¡Correcto!"));
    }

    /** Fallar una respuesta debe restar un corazón y mantener al mismo animal. */
    @Test
    void falloRestaUnaVidaYNoAvanza() {
        Animal actual = gestor.getAnimalActual();
        Habitat incorrecto = (actual.getHabitat() == Habitat.ANDINA) ? Habitat.CARIBE : Habitat.ANDINA;

        ResultadoValidacion res = gestor.verificarRespuesta(incorrecto, null, 5.0);

        assertFalse(res.isAcierto());
        assertEquals(2, gestor.getVidasRestantes());
        assertEquals(0, gestor.getIndiceAnimalActual());
        assertEquals(actual, gestor.getAnimalActual());
    }

    /** Perder las 3 vidas debe activar Game Over y bloquear jugadas posteriores. */
    @Test
    void tresFallosActivanGameOver() {
        Animal actual = gestor.getAnimalActual();
        Habitat incorrecto = (actual.getHabitat() == Habitat.ANDINA) ? Habitat.CARIBE : Habitat.ANDINA;

        gestor.verificarRespuesta(incorrecto, null, 3.0);
        gestor.verificarRespuesta(incorrecto, null, 3.0);
        ResultadoValidacion tercero = gestor.verificarRespuesta(incorrecto, null, 3.0);

        assertTrue(tercero.isGameOver());
        assertTrue(gestor.isGameOver());
        assertEquals(0, gestor.getVidasRestantes());
        assertNull(gestor.getAnimalActual());
        assertThrows(IllegalStateException.class, () -> gestor.verificarRespuesta(incorrecto, null, 1.0));
    }

    /** Completar los 5 niveles (25 animales) debe marcar el juego como completado. */
    @Test
    void completarLosCincoNivelesFinalizaElJuego() {
        for (int nivel = 1; nivel <= 5; nivel++) {
            assertEquals(nivel, gestor.getNivelActual());
            for (int i = 0; i < 5; i++) {
                Animal actual = gestor.getAnimalActual();
                ResultadoValidacion res = gestor.verificarRespuesta(
                        actual.getHabitat(), actual.getNivelAmenaza(), 10.0);
                assertTrue(res.isAcierto());
            }
        }
        assertTrue(gestor.isJuegoCompletado());
        assertFalse(gestor.isGameOver());
        assertNull(gestor.getAnimalActual());
    }

    /** En nivel 5 debe exigirse tanto el hábitat como el nivel de amenaza correctos. */
    @Test
    void nivel5ExigeHabitatYAmenazaCorrectos() {
        // Avanzar los primeros 4 niveles (20 animales)
        for (int i = 0; i < 20; i++) {
            Animal actual = gestor.getAnimalActual();
            gestor.verificarRespuesta(actual.getHabitat(), actual.getNivelAmenaza(), 5.0);
        }
        assertEquals(5, gestor.getNivelActual());

        Animal actual = gestor.getAnimalActual();
        NivelAmenaza amenazaErronea = (actual.getNivelAmenaza() == NivelAmenaza.VULNERABLE)
                ? NivelAmenaza.EN_PELIGRO
                : NivelAmenaza.VULNERABLE;

        ResultadoValidacion fallo = gestor.verificarRespuesta(actual.getHabitat(), amenazaErronea, 5.0);
        assertFalse(fallo.isAcierto());
        assertEquals(2, gestor.getVidasRestantes());
    }
    
    /** A la mitad del tiempo de referencia se obtiene la mitad de la bonificación. */
    @Test
    void puntajeAMitadDeTiempoEs150() {
        assertEquals( 150 , gestor.calcularPuntaje( 15 ));
    }
    
    /** Una respuesta instantánea obtiene el puntaje máximo. */
    @Test
    void respuestaInstantaneaDa200() {
        assertEquals( 200 , gestor.calcularPuntaje( 0 ));
    }

    /** Justo en el tiempo de referencia solo se obtienen los puntos base. */
    @Test
    void respuestaEnElLimiteDa100() {
        assertEquals( 100 , gestor.calcularPuntaje( 30 ));
    }

    /** Pasado el tiempo de referencia tampoco hay bonificación. */
    @Test
    void respuestaTardiaDa100() {
        assertEquals( 100 , gestor.calcularPuntaje( 45 ));
    }
    
    /** Un tiempo negativo no es válido y debe lanzar excepción. */
    @Test
    void tiempoNegativoLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> gestor.calcularPuntaje(-1));
    }

    /** Al superar un nivel, las vidas del jugador deben restaurarse a 3 corazones. */
    @Test
    void alSuperarUnNivelSeRestauranLasTresVidas() {
        Animal primero = gestor.getAnimalActual();
        Habitat incorrecto = (primero.getHabitat() == Habitat.ANDINA) ? Habitat.CARIBE : Habitat.ANDINA;

        // Perder 2 corazones en el nivel 1
        gestor.verificarRespuesta(incorrecto, null, 2.0);
        gestor.verificarRespuesta(incorrecto, null, 2.0);
        assertEquals(1, gestor.getVidasRestantes());

        // Completar los 5 animales del nivel 1
        ResultadoValidacion ultimo = null;
        for (int i = 0; i < 5; i++) {
            Animal actual = gestor.getAnimalActual();
            ultimo = gestor.verificarRespuesta(actual.getHabitat(), actual.getNivelAmenaza(), 4.0);
            assertTrue(ultimo.isAcierto());
        }

        assertTrue(ultimo.isNivelCompletado());
        assertEquals(2, gestor.getNivelActual());
        assertEquals(GestorJuego.VIDAS_INICIALES, gestor.getVidasRestantes());
        assertEquals(GestorJuego.VIDAS_INICIALES, ultimo.getVidasRestantes());
    }
}
