package modelo;

/**
 * Representa las regiones o hábitats de Colombia donde puede vivir un animal.
 * Se usa para validar si el jugador soltó el animal en la zona correcta.
 */
public enum Habitat {

    /** Región Amazónica. */
    AMAZONICA("Amazónica"),

    /** Región Andina. */
    ANDINA("Andina"),

    /** Región Caribe. */
    CARIBE("Caribe"),

    /** Región Pacífica. */
    PACIFICA("Pacífica"),

    /** Región de la Orinoquía. */
    ORINOQUIA("Orinoquía");

    /** Nombre con tildes para mostrar en pantalla. */
    private final String nombreVisible;

    /**
     * Crea un hábitat con su nombre para mostrar.
     *
     * @param nombreVisible nombre del hábitat tal como se muestra al jugador
     */
    Habitat(String nombreVisible) {
        this.nombreVisible = nombreVisible;
    }

    /**
     * Devuelve el nombre del hábitat para mostrarlo en pantalla.
     *
     * @return nombre con tildes, por ejemplo "Pacífica"
     */
    public String getNombreVisible() {
        return nombreVisible;
    }
}