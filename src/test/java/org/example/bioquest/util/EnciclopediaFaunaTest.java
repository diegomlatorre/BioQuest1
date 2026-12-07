package org.example.bioquest.util;

import modelo.Animal;
import modelo.CatalogoAnimales;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class EnciclopediaFaunaTest {

    @Test
    void todasLas25EspeciesTienenFichaVerificableCompleta() {
        CatalogoAnimales catalogo = new CatalogoAnimales();
        Set<Integer> numeros = new HashSet<>();

        for (Animal animal : catalogo.getAnimales()) {
            EnciclopediaFauna.FichaFauna ficha = EnciclopediaFauna.getFicha(animal);
            assertNotNull(ficha, "Falta ficha científica para: " + animal.getNombre());
            assertFalse(ficha.nombreCientifico().isBlank(), "Falta nombre científico: " + animal.getNombre());
            assertFalse(ficha.descripcionAmpliada().isBlank(), "Falta descripción ampliada: " + animal.getNombre());
            assertFalse(ficha.distribucionColombia().isBlank(), "Falta distribución: " + animal.getNombre());
            assertFalse(ficha.dietaYBiologia().isBlank(), "Falta biología/dieta: " + animal.getNombre());
            assertFalse(ficha.amenazas().isBlank(), "Faltan amenazas: " + animal.getNombre());
            assertFalse(ficha.fuente().isBlank(), "Faltan fuentes verificables: " + animal.getNombre());
            assertNotNull(SpriteAnimator.class.getResource(
                    "/org/example/bioquest/imagenes/animaleshd/" + SpriteAnimator.extractKey(animal) + ".jpg"),
                    "Falta fotografía HD para: " + animal.getNombre());
            numeros.add(ficha.numeroCarta());
        }

        assertEquals(25, numeros.size(), "Cada especie debe tener un número único de carta (1 a 25)");
    }
}
