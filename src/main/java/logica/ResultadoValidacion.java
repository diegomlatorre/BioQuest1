package logica;

/**
 * Encapsula el diagnóstico de una jugada verificada al presionar el botón "Verificar".
 * <p>
 * Comunica de forma limpia a la interfaz gráfica si el jugador acertó, los puntos sumados,
 * el puntaje acumulado, los corazones restantes, el mensaje educativo o de error y si el
 * nivel o la partida han terminado.
 * </p>
 *
 * @author Diego Mauricio Latorre
 * @author Miguel Yesid Hernández Gómez
 * @author Jhan Carlos López Cadena
 */
public class ResultadoValidacion {

    /** Indica si la respuesta del jugador fue correcta. */
    private final boolean acierto;

    /** Puntos ganados en el intento actual (0 si hubo fallo). */
    private final int puntosObtenidos;

    /** Puntaje total acumulado del jugador tras procesar la jugada. */
    private final int puntajeTotal;

    /** Cantidad de corazones (vidas) restantes del jugador. */
    private final int vidasRestantes;

    /** Mensaje educativo con la pista de la especie o explicación del error. */
    private final String mensaje;

    /** Indica si el nivel actual se completó tras este acierto. */
    private final boolean nivelCompletado;

    /** Indica si el jugador perdió todos sus corazones (Game Over). */
    private final boolean gameOver;

    /** Indica si el jugador completó los 5 niveles del juego. */
    private final boolean juegoCompletado;

    /**
     * Construye una instancia inmutable con el resultado de la verificación.
     *
     * @param acierto         {@code true} si la respuesta fue acertada; {@code false} en caso contrario
     * @param puntosObtenidos puntos obtenidos en la jugada actual, 0 si hubo fallo
     * @param puntajeTotal    puntaje acumulado en la partida después de procesar la jugada
     * @param vidasRestantes  vidas restantes del jugador (0 a 3)
     * @param mensaje         retroalimentación para mostrar en pantalla
     * @param nivelCompletado {@code true} si se completaron los 5 animales del nivel actual
     * @param gameOver        {@code true} si el jugador se quedó sin vidas
     * @param juegoCompletado {@code true} si se superaron todos los niveles
     */
    public ResultadoValidacion(boolean acierto, int puntosObtenidos, int puntajeTotal,
                               int vidasRestantes, String mensaje, boolean nivelCompletado,
                               boolean gameOver, boolean juegoCompletado) {
        this.acierto = acierto;
        this.puntosObtenidos = puntosObtenidos;
        this.puntajeTotal = puntajeTotal;
        this.vidasRestantes = vidasRestantes;
        this.mensaje = mensaje;
        this.nivelCompletado = nivelCompletado;
        this.gameOver = gameOver;
        this.juegoCompletado = juegoCompletado;
    }

    /**
     * Indica si el jugador acertó la clasificación.
     *
     * @return true si fue acierto; false si fue fallo
     */
    public boolean isAcierto() {
        return acierto;
    }

    /**
     * Devuelve los puntos obtenidos en el intento actual.
     *
     * @return puntos sumados en la jugada
     */
    public int getPuntosObtenidos() {
        return puntosObtenidos;
    }

    /**
     * Devuelve el puntaje total acumulado en la partida.
     *
     * @return puntaje total
     */
    public int getPuntajeTotal() {
        return puntajeTotal;
    }

    /**
     * Devuelve la cantidad de corazones restantes.
     *
     * @return vidas restantes
     */
    public int getVidasRestantes() {
        return vidasRestantes;
    }

    /**
     * Devuelve el mensaje de retroalimentación para el jugador.
     *
     * @return mensaje descriptivo o de error
     */
    public String getMensaje() {
        return mensaje;
    }

    /**
     * Indica si el nivel actual finalizó con este acierto.
     *
     * @return true si se completó el nivel; false si aún quedan animales
     */
    public boolean isNivelCompletado() {
        return nivelCompletado;
    }

    /**
     * Indica si la partida terminó por pérdida de las 3 vidas.
     *
     * @return true si ocurrió Game Over; false en caso contrario
     */
    public boolean isGameOver() {
        return gameOver;
    }

    /**
     * Indica si se completaron exitosamente los 5 niveles del juego.
     *
     * @return true si el juego terminó con victoria; false en caso contrario
     */
    public boolean isJuegoCompletado() {
        return juegoCompletado;
    }
}
