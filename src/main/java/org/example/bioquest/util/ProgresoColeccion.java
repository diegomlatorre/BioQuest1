package org.example.bioquest.util;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import modelo.Animal;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Properties;
import java.util.Set;

/**
 * Gestiona y persiste las cartas coleccionables desbloqueadas en la Guía de Fauna.
 * Una especie se desbloquea automáticamente al clasificarla correctamente en partida.
 */
public final class ProgresoColeccion {

    private static final Path STORAGE_FILE = Path.of(
            System.getProperty("user.home"), ".bioquest", "coleccion.properties");
    private static final ProgresoColeccion INSTANCE = new ProgresoColeccion();

    private final Set<String> desbloqueadas = new HashSet<>();
    private final IntegerProperty cantidadDesbloqueadas = new SimpleIntegerProperty(0);

    private ProgresoColeccion() {
        cargar();
    }

    public static ProgresoColeccion getInstance() {
        return INSTANCE;
    }

    /**
     * Desbloquea la carta de un animal.
     *
     * @param animal especie acertada
     * @return {@code true} si fue desbloqueada por primera vez; {@code false} si ya la tenía
     */
    public boolean desbloquear(Animal animal) {
        if (animal == null) return false;
        String key = SpriteAnimator.extractKey(animal);
        if (key.isBlank()) return false;
        boolean nueva = desbloqueadas.add(key);
        if (nueva) {
            cantidadDesbloqueadas.set(desbloqueadas.size());
            guardar();
        }
        return nueva;
    }

    public boolean estaDesbloqueado(Animal animal) {
        if (animal == null) return false;
        return desbloqueadas.contains(SpriteAnimator.extractKey(animal));
    }

    public int getCantidadDesbloqueadas() {
        return cantidadDesbloqueadas.get();
    }

    public IntegerProperty cantidadDesbloqueadasProperty() {
        return cantidadDesbloqueadas;
    }

    public void reiniciarColeccion() {
        desbloqueadas.clear();
        cantidadDesbloqueadas.set(0);
        guardar();
    }

    private void cargar() {
        if (!Files.exists(STORAGE_FILE)) return;
        Properties props = new Properties();
        try (InputStream in = Files.newInputStream(STORAGE_FILE)) {
            props.load(in);
            String raw = props.getProperty("desbloqueadas", "");
            if (!raw.isBlank()) {
                for (String token : raw.split(",")) {
                    String k = token.trim();
                    if (!k.isEmpty()) {
                        desbloqueadas.add(k);
                    }
                }
            }
            cantidadDesbloqueadas.set(desbloqueadas.size());
        } catch (IOException e) {
            System.err.println("No se pudo cargar el progreso de la colección: " + e.getMessage());
        }
    }

    private void guardar() {
        Properties props = new Properties();
        props.setProperty("desbloqueadas", String.join(",", desbloqueadas));
        try {
            Files.createDirectories(STORAGE_FILE.getParent());
            try (OutputStream out = Files.newOutputStream(STORAGE_FILE)) {
                props.store(out, "BioQuest - Cartas de fauna desbloqueadas");
            }
        } catch (IOException e) {
            System.err.println("No se pudo guardar el progreso de la colección: " + e.getMessage());
        }
    }
}
