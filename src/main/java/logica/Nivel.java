package logica;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import modelo.Animal;
import modelo.CatalogoAnimales;
import modelo.Habitat;
import modelo.NivelAmenaza;

/**
 * Representa un nivel individual del juego educativo "BioQuest: Descubriendo la fauna de Colombia".
 *
 * @author Diego Mauricio Latorre
 * @author Miguel Yesid Hernández Gómez
 * @author Jhan Carlos López Cadena
 */
public class Nivel {

    /**
     * Modalidades de evaluación disponibles para un nivel del juego.
     */
    public enum TipoNivel {

        /** Valida únicamente el hábitat de la especie. */
        SOLO_HABITAT,

        /** Valida únicamente la categoría de amenaza UICN de la especie. */
        SOLO_AMENAZA,

        /** Valida simultáneamente el hábitat y la categoría de amenaza UICN. */
        HABITAT_Y_AMENAZA
    }

    /** Número identificador del nivel (1 a 5). */
    private final int numeroNivel;

    /** Modalidad de clasificación exigida en este nivel. */
    private final TipoNivel tipoNivel;

    /** Lista de animales asignados a este nivel. */
    private final List<Animal> animales;

    /** Índice basado en cero del animal actualmente activo dentro de la lista. */
    private int indiceActual;

    /** Indica si todos los animales del nivel han sido clasificados correctamente. */
    private boolean completado;

    /**
     * Construye un nivel a partir de su número, su tipo de evaluación y su lista de animales.
     *
     * @param numeroNivel número del nivel (debe ser mayor o igual a 1)
     * @param tipoNivel   modalidad de evaluación del nivel; no puede ser nula
     * @param animales    lista de animales del nivel; no puede ser nula ni vacía
     * @throws IllegalArgumentException si los parámetros no cumplen las precondiciones
     */
    public Nivel(int numeroNivel, TipoNivel tipoNivel, List<Animal> animales) {
        if (numeroNivel < 1) {
            throw new IllegalArgumentException("El número de nivel debe ser mayor o igual a 1");
        }
        if (tipoNivel == null) {
            throw new IllegalArgumentException("El tipo de nivel no puede ser nulo");
        }
        if (animales == null || animales.isEmpty()) {
            throw new IllegalArgumentException("La lista de animales del nivel no puede estar vacía");
        }
        this.numeroNivel = numeroNivel;
        this.tipoNivel = tipoNivel;
        this.animales = new ArrayList<>(animales);
        reiniciar();
    }

    /**
     * Construye un nivel a partir de un {@link CatalogoAnimales} y un número de nivel (1 a 5).
     *
     * @param catalogo    catálogo oficial con los animales por nivel; no puede ser nulo
     * @param numeroNivel número de nivel de 1 a {@link CatalogoAnimales#TOTAL_NIVELES}
     * @throws IllegalArgumentException si el catálogo es nulo o el nivel está fuera de rango
     */
    public Nivel(CatalogoAnimales catalogo, int numeroNivel) {
        if (catalogo == null) {
            throw new IllegalArgumentException("El catálogo de animales no puede ser nulo");
        }
        this.numeroNivel = numeroNivel;
        this.tipoNivel = determinarTipoNivel(numeroNivel);
        this.animales = catalogo.getAnimalesDelNivel(numeroNivel);
        reiniciar();
    }

    /**
     * Determina la modalidad de validación según el número de nivel.
     *
     * @param nivel número de nivel (1 a 5)
     * @return tipo de nivel correspondiente
     */
    private static TipoNivel determinarTipoNivel(int nivel) {
        if (nivel == 4) {
            return TipoNivel.SOLO_AMENAZA;
        } else if (nivel == 5) {
            return TipoNivel.HABITAT_Y_AMENAZA;
        } else {
            return TipoNivel.SOLO_HABITAT;
        }
    }

    /**
     * Restablece el progreso del nivel al primer animal y marca el nivel como no completado.
     */
    public final void reiniciar() {
        this.indiceActual = 0;
        this.completado = false;
    }

    /**
     * Devuelve el número del nivel.
     *
     * @return número de nivel
     */
    public int getNumeroNivel() {
        return numeroNivel;
    }

    /**
     * Devuelve el tipo de evaluación del nivel.
     *
     * @return modalidad {@link TipoNivel}
     */
    public TipoNivel getTipoNivel() {
        return tipoNivel;
    }

    /**
     * Devuelve una copia de la lista de animales de este nivel.
     *
     * @return lista con los animales del nivel
     */
    public List<Animal> getAnimales() {
        return new ArrayList<>(animales);
    }

    /**
     * Devuelve una vista no modificable de los animales del nivel.
     *
     * @return lista no modificable de animales
     */
    public List<Animal> getAnimalesNoModificables() {
        return Collections.unmodifiableList(animales);
    }

    /**
     * Devuelve el índice basado en cero del animal actual dentro del nivel.
     *
     * @return índice del animal activo
     */
    public int getIndiceActual() {
        return indiceActual;
    }

    /**
     * Devuelve el animal actualmente activo para clasificar en este nivel.
     *
     * @return animal actual, o {@code null} si el nivel ya fue completado
     */
    public Animal getAnimalActual() {
        if (completado || indiceActual < 0 || indiceActual >= animales.size()) {
            return null;
        }
        return animales.get(indiceActual);
    }

    /**
     * Verifica si la respuesta propuesta para el animal actual es correcta según el
     * {@link TipoNivel} de este nivel.
     *
     * @param habitatElegido hábitat elegido por el jugador (puede ser {@code null} si no aplica)
     * @param amenazaElegida categoría de amenaza elegida (puede ser {@code null} si no aplica)
     * @return {@code true} si cumple las reglas del nivel para el animal actual; {@code false} en caso contrario
     */
    public boolean verificarRespuesta(Habitat habitatElegido, NivelAmenaza amenazaElegida) {
        Animal actual = getAnimalActual();
        if (actual == null) {
            return false;
        }
        switch (tipoNivel) {
            case SOLO_HABITAT:
                return actual.esHabitatCorrecto(habitatElegido);
            case SOLO_AMENAZA:
                return actual.esAmenazaCorrecta(amenazaElegida);
            case HABITAT_Y_AMENAZA:
                return actual.esHabitatCorrecto(habitatElegido)
                        && actual.esAmenazaCorrecta(amenazaElegida);
            default:
                return false;
        }
    }

    /**
     * Avanza al siguiente animal del nivel tras un acierto. Si era el último animal,
     * marca el nivel como completado.
     *
     * @return {@code true} si con este avance se completó el nivel; {@code false} si quedan animales
     */
    public boolean avanzarAnimal() {
        if (completado) {
            return true;
        }
        if (indiceActual + 1 < animales.size()) {
            indiceActual++;
            return false;
        } else {
            completado = true;
            return true;
        }
    }

    /**
     * Indica si el nivel ya fue completado en su totalidad.
     *
     * @return {@code true} si se completaron todos los animales del nivel; {@code false} en caso contrario
     */
    public boolean isCompletado() {
        return completado;
    }
}
