package modelo;

/**
 * Representa un animal de Colombia que el jugador debe ubicar en su hábitat
 * y en su nivel de amenaza. Sus datos no cambian una vez creado el objeto.
 */
public class Animal {

    /** Nombre común del animal, por ejemplo "Oso de anteojos". */
    private final String nombre;

    /** Región o hábitat donde vive el animal. */
    private final Habitat habitat;

    /** Categoría de conservación del animal según la UICN. */
    private final NivelAmenaza nivelAmenaza;

    /** Descripción corta que se muestra al acertar, con una pista sobre la especie. */
    private final String descripcion;

    /** Ruta del archivo de imagen del animal. */
    private final String rutaImagen;

    /**
     * Crea un animal con todos sus datos.
     *
     * @param nombre       nombre común del animal; no puede ser nulo ni vacío
     * @param habitat      hábitat donde vive; no puede ser nulo
     * @param nivelAmenaza categoría de amenaza; no puede ser nula
     * @param descripcion  descripción corta de la especie
     * @param rutaImagen   ruta de la imagen del animal
     * @throws IllegalArgumentException si el nombre está vacío o si el hábitat
     *                                  o el nivel de amenaza son nulos
     */
    public Animal(String nombre, Habitat habitat, NivelAmenaza nivelAmenaza,
                  String descripcion, String rutaImagen) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del animal no puede estar vacío");
        }
        if (habitat == null) {
            throw new IllegalArgumentException("El hábitat del animal no puede ser nulo");
        }
        if (nivelAmenaza == null) {
            throw new IllegalArgumentException("El nivel de amenaza no puede ser nulo");
        }
        this.nombre = nombre;
        this.habitat = habitat;
        this.nivelAmenaza = nivelAmenaza;
        this.descripcion = descripcion;
        this.rutaImagen = rutaImagen;
    }

    /**
     * Indica si el hábitat elegido por el jugador es el del animal.
     *
     * @param habitatElegido hábitat donde el jugador soltó al animal
     * @return true si coincide con el hábitat real del animal; false en caso contrario
     */
    public boolean esHabitatCorrecto(Habitat habitatElegido) {
        return this.habitat == habitatElegido;
    }

    /**
     * Indica si la categoría de amenaza elegida por el jugador es la del animal.
     *
     * @param amenazaElegida categoría donde el jugador soltó al animal
     * @return true si coincide con el nivel de amenaza real; false en caso contrario
     */
    public boolean esAmenazaCorrecta(NivelAmenaza amenazaElegida) {
        return this.nivelAmenaza == amenazaElegida;
    }

    /**
     * Devuelve el nombre común del animal.
     *
     * @return nombre del animal
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Devuelve el hábitat donde vive el animal.
     *
     * @return hábitat del animal
     */
    public Habitat getHabitat() {
        return habitat;
    }

    /**
     * Devuelve la categoría de amenaza del animal.
     *
     * @return nivel de amenaza del animal
     */
    public NivelAmenaza getNivelAmenaza() {
        return nivelAmenaza;
    }

    /**
     * Devuelve la descripción corta del animal.
     *
     * @return descripción de la especie
     */
    public String getDescripcion() {
        return descripcion;
    }

    /**
     * Devuelve la ruta de la imagen del animal.
     *
     * @return ruta del archivo de imagen
     */
    public String getRutaImagen() {
        return rutaImagen;
    }
}