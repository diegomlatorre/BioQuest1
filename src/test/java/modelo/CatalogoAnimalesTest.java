package modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Pruebas unitarias de la clase {@link CatalogoAnimales}.
 */
class CatalogoAnimalesTest {

    /** Catálogo que se crea de nuevo antes de cada prueba. */
    private CatalogoAnimales catalogo;

    /**
     * Crea un catálogo nuevo antes de cada prueba.
     */
    @BeforeEach
    void preparar() {
        catalogo = new CatalogoAnimales();
    }

    /** El catálogo debe cargar los 25 animales del juego. */
    @Test
    void catalogoCargaLos25Animales() {
        assertEquals(25, catalogo.getAnimales().size());
    }

    /** Cada uno de los 5 niveles debe tener exactamente 5 animales. */
    @Test
    void cadaNivelTieneCincoAnimales() {
        for (int nivel = 1; nivel <= CatalogoAnimales.TOTAL_NIVELES; nivel++) {
            assertEquals(CatalogoAnimales.ANIMALES_POR_NIVEL,
                    catalogo.getAnimalesDelNivel(nivel).size(),
                    "El nivel " + nivel + " no tiene 5 animales");
        }
    }

    /** Pedir un nivel que no existe debe lanzar una excepción. */
    @Test
    void nivelFueraDeRangoLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> catalogo.getAnimalesDelNivel(0));
        assertThrows(IllegalArgumentException.class, () -> catalogo.getAnimalesDelNivel(6));
    }

    /** Ningún animal debe aparecer dos veces en el catálogo. */
    @Test
    void noHayAnimalesRepetidos() {
        Set<String> nombres = new HashSet<>();
        for (Animal animal : catalogo.getAnimales()) {
            nombres.add(animal.getNombre());
        }
        assertEquals(25, nombres.size());
    }

    /** En los niveles de hábitat (1, 2, 3 y 5) debe haber un animal por región. */
    @Test
    void nivelesDeHabitatTienenUnAnimalPorRegion() {
        int[] nivelesDeHabitat = {1, 2, 3, 5};
        for (int nivel : nivelesDeHabitat) {
            Set<Habitat> regiones = new HashSet<>();
            for (Animal animal : catalogo.getAnimalesDelNivel(nivel)) {
                regiones.add(animal.getHabitat());
            }
            assertEquals(Habitat.values().length, regiones.size(),
                    "El nivel " + nivel + " no cubre las 5 regiones");
        }
    }

    /** El nivel 4 debe tener un animal de cada categoría de amenaza. */
    @Test
    void nivel4CubreLasCincoCategorias() {
        Set<NivelAmenaza> categorias = new HashSet<>();
        for (Animal animal : catalogo.getAnimalesDelNivel(4)) {
            categorias.add(animal.getNivelAmenaza());
        }
        assertEquals(NivelAmenaza.values().length, categorias.size());
    }

    /** Filtrar por hábitat debe devolver solo los animales de esa región. */
    @Test
    void filtrarPorHabitatDevuelveSoloEsosAnimales() {
        List<Animal> andinos = catalogo.getPorHabitat(Habitat.ANDINA);

        assertEquals(4, andinos.size());
        for (Animal animal : andinos) {
            assertEquals(Habitat.ANDINA, animal.getHabitat());
        }
    }

    /** Modificar la lista de un nivel no debe alterar el catálogo original. */
    @Test
    void getAnimalesDelNivelDevuelveUnaCopia() {
        List<Animal> copia = catalogo.getAnimalesDelNivel(1);
        copia.clear();

        assertEquals(5, catalogo.getAnimalesDelNivel(1).size());
    }

    /** Todos los animales deben tener una descripción para mostrar al acertar. */
    @Test
    void todosLosAnimalesTienenDescripcion() {
        for (Animal animal : catalogo.getAnimales()) {
            assertFalse(animal.getDescripcion().isBlank(),
                    "Falta la descripción de " + animal.getNombre());
        }
    }
}