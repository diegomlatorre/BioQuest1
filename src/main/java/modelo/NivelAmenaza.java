package modelo;

/**
 * Categorías de conservación de la UICN usadas para clasificar a los animales.
 * Van de menor a mayor riesgo de extinción.
 */
public enum NivelAmenaza {

    /** Preocupación menor: especie con riesgo bajo. */
    PREOCUPACION_MENOR("Preocupación menor"),

    /** Casi amenazado: especie cercana a ser amenazada. */
    CASI_AMENAZADO("Casi amenazado"),

    /** Vulnerable: especie con riesgo alto de extinción. */
    VULNERABLE("Vulnerable"),

    /** En peligro: especie con riesgo muy alto de extinción. */
    EN_PELIGRO("En peligro"),

    /** En peligro crítico: especie con riesgo extremo de extinción. */
    EN_PELIGRO_CRITICO("En peligro crítico");

    /** Nombre con tildes para mostrar en pantalla. */
    private final String nombreVisible;

    /**
     * Crea una categoría de amenaza con su nombre para mostrar.
     *
     * @param nombreVisible nombre de la categoría tal como se muestra al jugador
     */
    NivelAmenaza(String nombreVisible) {
        this.nombreVisible = nombreVisible;
    }

    /**
     * Devuelve el nombre de la categoría para mostrarlo en pantalla.
     *
     * @return nombre con tildes, por ejemplo "En peligro crítico"
     */
    public String getNombreVisible() {
        return nombreVisible;
    }
}