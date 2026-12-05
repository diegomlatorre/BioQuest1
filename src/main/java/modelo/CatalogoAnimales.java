package modelo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Guarda los 25 animales del juego, organizados en 5 niveles de 5 animales,
 * y permite consultarlos por nivel o por hábitat.
 * <p>
 * Niveles 1, 2, 3 y 5: el jugador ubica al animal en su hábitat (el nivel 5 también
 * pide su nivel de amenaza). Nivel 4: el jugador clasifica al animal por su nivel
 * de amenaza. Las categorías de amenaza siguen la Lista Roja de la UICN.
 */
public class CatalogoAnimales {

    /** Número total de niveles del juego. */
    public static final int TOTAL_NIVELES = 5;

    /** Número de animales que tiene cada nivel. */
    public static final int ANIMALES_POR_NIVEL = 5;

    /** Animales de cada nivel: la clave es el número de nivel (1 a 5). */
    private final Map<Integer, List<Animal>> animalesPorNivel;

    /**
     * Crea el catálogo con los 5 niveles vacíos y carga los animales del juego.
     */
    public CatalogoAnimales() {
        animalesPorNivel = new HashMap<>();
        for (int nivel = 1; nivel <= TOTAL_NIVELES; nivel++) {
            animalesPorNivel.put(nivel, new ArrayList<>());
        }
        cargarAnimales();
    }

    /**
     * Agrega un animal a la lista de un nivel.
     *
     * @param nivel  número de nivel (1 a 5)
     * @param animal animal que se agrega a ese nivel
     */
    private void agregar(int nivel, Animal animal) {
        animalesPorNivel.get(nivel).add(animal);
    }

    /**
     * Carga los 25 animales del juego con sus datos. En el nivel 4 el hábitat es
     * solo informativo: son animales que viven en varias regiones y se ubican
     * por su nivel de amenaza, no por su hábitat.
     */
    private void cargarAnimales() {
        // Nivel 1: un animal por región (hábitat)
        agregar(1, new Animal("Delfín rosado", Habitat.AMAZONICA, NivelAmenaza.EN_PELIGRO,
                "Es el delfín de agua dulce más grande que se conoce y vive en los ríos de la Amazonia.",
                "imagenes/delfin_rosado.png"));
        agregar(1, new Animal("Oso de anteojos", Habitat.ANDINA, NivelAmenaza.VULNERABLE,
                "Es el único oso de Suramérica y habita en los bosques de montaña de los Andes.",
                "imagenes/oso_anteojos.png"));
        agregar(1, new Animal("Tití cabeciblanco", Habitat.CARIBE, NivelAmenaza.EN_PELIGRO_CRITICO,
                "Primate endémico de Colombia, de menos de 500 gramos y con una cresta de pelo blanco.",
                "imagenes/titi_cabeciblanco.png"));
        agregar(1, new Animal("Caimán llanero", Habitat.ORINOQUIA, NivelAmenaza.EN_PELIGRO_CRITICO,
                "Reptil endémico de la Orinoquía colombo-venezolana que puede superar los seis metros.",
                "imagenes/caiman_llanero.png"));
        agregar(1, new Animal("Rana dorada venenosa", Habitat.PACIFICA, NivelAmenaza.EN_PELIGRO,
                "Se considera el vertebrado más venenoso del mundo y vive en la costa del Pacífico colombiano.",
                "imagenes/rana_dorada.png"));

        // Nivel 2: un animal por región (hábitat)
        agregar(2, new Animal("Cóndor de los Andes", Habitat.ANDINA, NivelAmenaza.VULNERABLE,
                "Gran ave de los Andes que habita pastizales abiertos y zonas de montaña de hasta 5000 metros.",
                "imagenes/condor_andes.png"));
        agregar(2, new Animal("Capibara", Habitat.ORINOQUIA, NivelAmenaza.PREOCUPACION_MENOR,
                "Conocido como chigüiro, es una especie clave de los ecosistemas de sabana de la Orinoquía.",
                "imagenes/capibara.png"));
        agregar(2, new Animal("Manatí amazónico", Habitat.AMAZONICA, NivelAmenaza.VULNERABLE,
                "Mamífero acuático herbívoro que vive únicamente en la cuenca del Amazonas.",
                "imagenes/manati_amazonico.png"));
        agregar(2, new Animal("Ballena jorobada", Habitat.PACIFICA, NivelAmenaza.PREOCUPACION_MENOR,
                "Entre julio y octubre llega al Pacífico colombiano tras recorrer unos 8.500 kilómetros desde la Antártida.",
                "imagenes/ballena_jorobada.png"));
        agregar(2, new Animal("Paujil de pico azul", Habitat.CARIBE, NivelAmenaza.EN_PELIGRO_CRITICO,
                "Ave que solo existe en Colombia y ha perdido más del 90 % de su hábitat viable en 25 años.",
                "imagenes/paujil_pico_azul.png"));

        // Nivel 3: un animal por región (hábitat)
        agregar(3, new Animal("Tapir de montaña", Habitat.ANDINA, NivelAmenaza.EN_PELIGRO,
                "También llamado danta de páramo, vive en los bosques nublados y páramos de los Andes.",
                "imagenes/tapir_montana.png"));
        agregar(3, new Animal("Mico bonito del Caquetá", Habitat.AMAZONICA, NivelAmenaza.EN_PELIGRO_CRITICO,
                "Primate descubierto en 2010 que solo vive en el piedemonte amazónico de Caquetá y Cauca.",
                "imagenes/mico_bonito.png"));
        agregar(3, new Animal("Rana de Lehmann", Habitat.PACIFICA, NivelAmenaza.EN_PELIGRO_CRITICO,
                "Rana venenosa endémica de Colombia que vive en la selva del Pacífico, cerca del río Anchicayá.",
                "imagenes/rana_lehmann.png"));
        agregar(3, new Animal("Flamenco rosado", Habitat.CARIBE, NivelAmenaza.PREOCUPACION_MENOR,
                "Ave que llega a las lagunas de La Guajira entre noviembre y marzo.",
                "imagenes/flamenco_rosado.png"));
        agregar(3, new Animal("Mono zocay", Habitat.ORINOQUIA, NivelAmenaza.VULNERABLE,
                "Primate endémico de la Orinoquía y el piedemonte llanero.",
                "imagenes/mono_zocay.png"));

        // Nivel 4: clasificación por nivel de amenaza (uno por categoría)
        agregar(4, new Animal("Mono aullador rojo", Habitat.AMAZONICA, NivelAmenaza.PREOCUPACION_MENOR,
                "Primate de aullido potente registrado en las regiones Caribe, Andina, Orinoquía y Amazonía.",
                "imagenes/mono_aullador.png"));
        agregar(4, new Animal("Jaguar", Habitat.AMAZONICA, NivelAmenaza.CASI_AMENAZADO,
                "Felino de gran tamaño con poblaciones en la Amazonía, la Orinoquía, el Chocó y el Caribe.",
                "imagenes/jaguar.png"));
        agregar(4, new Animal("Oso hormiguero gigante", Habitat.ORINOQUIA, NivelAmenaza.VULNERABLE,
                "Se alimenta de hormigas y termitas y vive en sabanas y bosques secos de la Orinoquía y el Caribe.",
                "imagenes/oso_hormiguero.png"));
        agregar(4, new Animal("Nutria gigante", Habitat.AMAZONICA, NivelAmenaza.EN_PELIGRO,
                "También llamada perro de agua, caza en los ríos, caños y lagunas de la Amazonía y la Orinoquía.",
                "imagenes/nutria_gigante.png"));
        agregar(4, new Animal("Pez sierra", Habitat.CARIBE, NivelAmenaza.EN_PELIGRO_CRITICO,
                "Pez de hocico dentado como una sierra; en el Caribe colombiano probablemente se extinguió a nivel local.",
                "imagenes/pez_sierra.png"));

        // Nivel 5: hábitat y nivel de amenaza a la vez
        agregar(5, new Animal("Cucarachero de Nicéforo", Habitat.ANDINA, NivelAmenaza.EN_PELIGRO_CRITICO,
                "Ave endémica del Cañón del Chicamocha, en Santander.",
                "imagenes/cucarachero_niceforo.png"));
        agregar(5, new Animal("Carranchina", Habitat.CARIBE, NivelAmenaza.EN_PELIGRO_CRITICO,
                "Tortuga endémica de los bosques secos del Caribe que ha perdido el 95 % de su hábitat.",
                "imagenes/carranchina.png"));
        agregar(5, new Animal("Lagartija de Malpelo", Habitat.PACIFICA, NivelAmenaza.PREOCUPACION_MENOR,
                "Reptil endémico de la isla Malpelo, en el Pacífico colombiano.",
                "imagenes/lagartija_malpelo.png"));
        agregar(5, new Animal("Cachicamo sabanero", Habitat.ORINOQUIA, NivelAmenaza.CASI_AMENAZADO,
                "Armadillo endémico de Colombia y Venezuela, propio de los Llanos Orientales.",
                "imagenes/cachicamo_sabanero.png"));
        agregar(5, new Animal("Delfín gris", Habitat.AMAZONICA, NivelAmenaza.EN_PELIGRO,
                "Delfín de río que habita el Amazonas y afluentes como el Caquetá, el Apaporis y el Putumayo.",
                "imagenes/delfin_gris.png"));
    }

    /**
     * Devuelve una copia de la lista con los animales de un nivel.
     *
     * @param nivel número de nivel, de 1 a {@link #TOTAL_NIVELES}
     * @return lista con los animales de ese nivel; modificarla no afecta al catálogo
     * @throws IllegalArgumentException si el nivel no está entre 1 y {@link #TOTAL_NIVELES}
     */
    public List<Animal> getAnimalesDelNivel(int nivel) {
        if (nivel < 1 || nivel > TOTAL_NIVELES) {
            throw new IllegalArgumentException(
                    "El nivel debe estar entre 1 y " + TOTAL_NIVELES + ", pero se pidió " + nivel);
        }
        return new ArrayList<>(animalesPorNivel.get(nivel));
    }

    /**
     * Devuelve una copia de la lista con todos los animales del catálogo,
     * ordenados por nivel.
     *
     * @return lista con los 25 animales; modificarla no afecta al catálogo
     */
    public List<Animal> getAnimales() {
        List<Animal> todos = new ArrayList<>();
        for (int nivel = 1; nivel <= TOTAL_NIVELES; nivel++) {
            todos.addAll(animalesPorNivel.get(nivel));
        }
        return todos;
    }

    /**
     * Devuelve los animales del catálogo cuyo hábitat coincide con el indicado.
     * Incluye a los del nivel 4, cuyo hábitat es solo informativo.
     *
     * @param habitat hábitat por el que se quiere filtrar
     * @return lista con los animales de ese hábitat; vacía si no hay ninguno
     *         ni si el hábitat es {@code null}
     */
    public List<Animal> getPorHabitat(Habitat habitat) {
        List<Animal> resultado = new ArrayList<>();
        for (Animal animal : getAnimales()) {
            if (animal.esHabitatCorrecto(habitat)) {
                resultado.add(animal);
            }
        }
        return resultado;
    }
}