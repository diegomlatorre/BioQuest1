package logica;

import java.util.List;
import modelo.Animal;
import modelo.CatalogoAnimales;
import modelo.Habitat;
import modelo.NivelAmenaza;

/**
 * Controla toda la lógica de negocio del juego educativo sobre fauna colombiana,
 * conectándose directamente con {@link CatalogoAnimales}, {@link Animal},
 * {@link Habitat} y {@link NivelAmenaza}.
 * <p>
 * Reglas de negocio implementadas:
 * <ul>
 *   <li>Niveles 1 a 3: valida únicamente el hábitat del animal.</li>
 *   <li>Nivel 4: valida únicamente el nivel de amenaza UICN del animal.</li>
 *   <li>Nivel 5: valida simultáneamente el hábitat y el nivel de amenaza.</li>
 *   <li>Sistema de 3 corazones: cada error resta 1 vida; con 0 vidas activa Game Over.
 *       Al completar un nivel y avanzar al siguiente, las vidas se restauran a 3.</li>
 *   <li>Puntaje por rapidez: 100 puntos base más hasta 100 puntos adicionales según el tiempo.</li>
 * </ul>
 *
 * @author Diego Mauricio Latorre
 * @author Miguel Yesid Hernández Gómez
 * @author Jhan Carlos López Cadena
 */
public class GestorJuego {

    /** Cantidad inicial de corazones con los que empieza el jugador. */
    public static final int VIDAS_INICIALES = 3;

    /** Puntos base otorgados por cada acierto. */
    public static final int PUNTOS_BASE_ACIERTO = 100;

    /** Bonificación máxima adicional cuando se responde de inmediato. */
    public static final int BONIFICACION_MAXIMA_TIEMPO = 100;

    /** Tiempo límite de referencia en segundos por animal para obtener bonificación. */
    public static final int TIEMPO_REFERENCIA_SEGUNDOS = 30;

    /** Catálogo oficial con los 25 animales organizados en 5 niveles. */
    private final CatalogoAnimales catalogo;

    /** Número de nivel actual en curso (1 a 5). */
    private int nivelActual;

    /** Lista de los 5 animales correspondientes al nivel en curso. */
    private List<Animal> animalesNivelActual;

    /** Índice basado en cero del animal actual dentro del nivel (0 a 4). */
    private int indiceAnimalActual;

    /** Cantidad de corazones restantes del jugador. */
    private int vidasRestantes;

    /** Puntaje total acumulado en la partida actual. */
    private int puntajeTotal;

    /** Indica si la partida terminó por pérdida total de corazones. */
    private boolean gameOver;

    /** Indica si el jugador completó los 5 niveles del juego. */
    private boolean juegoCompletado;

    /**
     * Inicia una nueva partida utilizando el catálogo completo de animales.
     */
    public GestorJuego() {
        this(new CatalogoAnimales());
    }

    /**
     * Inicia una nueva partida a partir de un catálogo de animales proporcionado.
     *
     * @param catalogo instancia de {@link CatalogoAnimales} con los niveles configurados
     * @throws IllegalArgumentException si el catálogo es nulo
     */
    public GestorJuego(CatalogoAnimales catalogo) {
        if (catalogo == null) {
            throw new IllegalArgumentException("El catálogo de animales no puede ser nulo");
        }
        this.catalogo = catalogo;
        reiniciarPartida();
    }

    /**
     * Restablece la partida a su estado inicial: nivel 1, primer animal, 3 vidas y 0 puntos.
     */
    public final void reiniciarPartida() {
        this.nivelActual = 1;
        this.animalesNivelActual = catalogo.getAnimalesDelNivel(1);
        this.indiceAnimalActual = 0;
        this.vidasRestantes = VIDAS_INICIALES;
        this.puntajeTotal = 0;
        this.gameOver = false;
        this.juegoCompletado = false;
    }

    /**
     * Devuelve el número del nivel actual (1 a 5).
     *
     * @return número de nivel en curso
     */
    public int getNivelActual() {
        return nivelActual;
    }

    /**
     * Devuelve el índice basado en cero del animal actual dentro del nivel (0 a 4).
     *
     * @return índice del animal activo
     */
    public int getIndiceAnimalActual() {
        return indiceAnimalActual;
    }

    /**
     * Devuelve el animal que el jugador debe clasificar en este momento.
     *
     * @return animal actual, o null si la partida ya terminó
     */
    public Animal getAnimalActual() {
        if (gameOver || juegoCompletado) {
            return null;
        }
        return animalesNivelActual.get(indiceAnimalActual);
    }

    /**
     * Devuelve los corazones restantes del jugador.
     *
     * @return vidas restantes (0 a 3)
     */
    public int getVidasRestantes() {
        return vidasRestantes;
    }

    /**
     * Devuelve el puntaje total acumulado por el jugador.
     *
     * @return puntaje total
     */
    public int getPuntajeTotal() {
        return puntajeTotal;
    }

    /**
     * Indica si la partida terminó por pérdida de los 3 corazones.
     *
     * @return true si ocurrió Game Over; false en caso contrario
     */
    public boolean isGameOver() {
        return gameOver;
    }

    /**
     * Indica si el jugador completó los 5 niveles del juego.
     *
     * @return true si el juego fue completado; false en caso contrario
     */
    public boolean isJuegoCompletado() {
        return juegoCompletado;
    }

    /**
     * Devuelve el catálogo de animales utilizado en la partida.
     *
     * @return catálogo de animales
     */
    public CatalogoAnimales getCatalogo() {
        return catalogo;
    }

    /**
     * Calcula los puntos obtenidos en un acierto según los segundos empleados en responder.
     *
     * @param tiempoSegundos segundos tardados por el jugador (debe ser mayor o igual a 0)
     * @return puntaje obtenido entre {@code PUNTOS_BASE_ACIERTO} y
     *         {@code PUNTOS_BASE_ACIERTO + BONIFICACION_MAXIMA_TIEMPO}
     * @throws IllegalArgumentException si el tiempo en segundos es negativo
     */
    public int calcularPuntaje(double tiempoSegundos) {
        if (tiempoSegundos < 0) {
            throw new IllegalArgumentException("El tiempo de respuesta no puede ser negativo");
        }
        if (tiempoSegundos >= TIEMPO_REFERENCIA_SEGUNDOS) {
            return PUNTOS_BASE_ACIERTO;
        }
        double factorRapidez = (TIEMPO_REFERENCIA_SEGUNDOS - tiempoSegundos) / TIEMPO_REFERENCIA_SEGUNDOS;
        int bonificacion = (int) Math.round(BONIFICACION_MAXIMA_TIEMPO * factorRapidez);
        return PUNTOS_BASE_ACIERTO + bonificacion;
    }

    /**
     * Verifica la respuesta del jugador según las reglas del nivel actual:
     * <ul>
     *   <li>Niveles 1, 2 y 3: comprueba {@code animal.esHabitatCorrecto(habitatElegido)}.</li>
     *   <li>Nivel 4: comprueba {@code animal.esAmenazaCorrecta(amenazaElegida)}.</li>
     *   <li>Nivel 5: comprueba tanto el hábitat como el nivel de amenaza.</li>
     * </ul>
     *
     * @param habitatElegido hábitat seleccionado por el jugador (puede ser null en nivel 4)
     * @param amenazaElegida nivel de amenaza seleccionado por el jugador (puede ser null en niveles 1 a 3)
     * @param tiempoSegundos tiempo empleado en responder
     * @return objeto {@link ResultadoValidacion} con el detalle de la jugada
     * @throws IllegalStateException si la partida ya finalizó por Game Over o victoria
     * @throws IllegalArgumentException si {@code tiempoSegundos} es negativo y la respuesta es correcta
     */
    public ResultadoValidacion verificarRespuesta(Habitat habitatElegido,
                                                  NivelAmenaza amenazaElegida,
                                                  double tiempoSegundos) {
        if (gameOver) {
            throw new IllegalStateException("La partida terminó (Game Over). Reinicie para volver a jugar.");
        }
        if (juegoCompletado) {
            throw new IllegalStateException("El juego ya fue completado.");
        }

        Animal animal = getAnimalActual();
        boolean correcto = evaluarRespuesta(animal, habitatElegido, amenazaElegida);

        if (correcto) {
            int puntos = calcularPuntaje(tiempoSegundos);
            puntajeTotal += puntos;
            String mensaje = "¡Correcto! " + animal.getDescripcion();
            boolean nivelFinalizado = avanzarProgreso();

            return new ResultadoValidacion(true, puntos, puntajeTotal, vidasRestantes,
                    mensaje, nivelFinalizado, false, juegoCompletado);
        } else {
            vidasRestantes--;
            if (vidasRestantes <= 0) {
                vidasRestantes = 0;
                gameOver = true;
            }
            String mensajeError = gameOver
                    ? "Has perdido tus 3 corazones. ¡Game Over!"
                    : "Incorrecto para " + animal.getNombre() + ". Te quedan " + vidasRestantes + " corazones.";

            return new ResultadoValidacion(false, 0, puntajeTotal, vidasRestantes,
                    mensajeError, false, gameOver, false);
        }
    }

    /**
     * Evalúa si la selección del jugador cumple los criterios del nivel en curso.
     *
     * @param animal         animal actual
     * @param habitatElegido hábitat elegido
     * @param amenazaElegida amenaza elegida
     * @return true si la respuesta es válida para el nivel actual
     */
    private boolean evaluarRespuesta(Animal animal, Habitat habitatElegido, NivelAmenaza amenazaElegida) {
        if (nivelActual >= 1 && nivelActual <= 3) {
            return animal.esHabitatCorrecto(habitatElegido);
        } else if (nivelActual == 4) {
            return animal.esAmenazaCorrecta(amenazaElegida);
        } else {
            return animal.esHabitatCorrecto(habitatElegido) && animal.esAmenazaCorrecta(amenazaElegida);
        }
    }

    /**
     * Avanza al siguiente animal del nivel o al siguiente nivel si ya se resolvieron los 5 animales.
     * Al avanzar a un nuevo nivel, restaura los corazones del jugador a {@link #VIDAS_INICIALES}.
     *
     * @return true si se completó el nivel actual; false si aún quedan animales en el nivel
     */
    private boolean avanzarProgreso() {
        if (indiceAnimalActual + 1 < CatalogoAnimales.ANIMALES_POR_NIVEL) {
            indiceAnimalActual++;
            return false;
        } else {
            if (nivelActual < CatalogoAnimales.TOTAL_NIVELES) {
                nivelActual++;
                animalesNivelActual = catalogo.getAnimalesDelNivel(nivelActual);
                indiceAnimalActual = 0;
                vidasRestantes = VIDAS_INICIALES;
            } else {
                juegoCompletado = true;
            }
            return true;
        }
    }
}
