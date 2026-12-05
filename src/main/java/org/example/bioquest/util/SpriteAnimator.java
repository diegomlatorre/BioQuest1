package org.example.bioquest.util;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Rectangle2D;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.util.Duration;
import modelo.Animal;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

/**
 * Carga, cachea y anima los sprites pixel-art de BioQuest (animales, nubes, título y mapas).
 */
public final class SpriteAnimator {

    private static final String BASE_PATH = "/org/example/bioquest/";
    private static final Map<String, Image> IMAGE_CACHE = new HashMap<>();
    private static final Map<String, StripMeta> STRIP_META = new HashMap<>();
    private static boolean loadedMeta = false;

    public record StripMeta(int frames, int frameWidth, int frameHeight) {}

    public record AnimatedSprite(ImageView view, Timeline timeline) {
        public void play() {
            if (timeline != null) timeline.play();
        }
        public void stop() {
            if (timeline != null) timeline.stop();
        }
    }

    private SpriteAnimator() {}

    private static void ensureMetaLoaded() {
        if (loadedMeta) return;
        loadedMeta = true;
        Properties props = new Properties();
        try (InputStream in = SpriteAnimator.class.getResourceAsStream(BASE_PATH + "imagenes/strips/sprites.properties")) {
            if (in != null) {
                props.load(in);
                for (String key : props.stringPropertyNames()) {
                    String[] parts = props.getProperty(key).split(",");
                    if (parts.length == 3) {
                        STRIP_META.put(key, new StripMeta(
                                Integer.parseInt(parts[0].trim()),
                                Integer.parseInt(parts[1].trim()),
                                Integer.parseInt(parts[2].trim())
                        ));
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("No se pudo cargar sprites.properties: " + e.getMessage());
        }
    }

    /**
     * Extrae la clave del sprite a partir de la ruta definida en {@link Animal#getRutaImagen()}.
     * Ejemplo: "imagenes/delfin_rosado.png" -> "delfin_rosado".
     */
    public static String extractKey(Animal animal) {
        String path = animal.getRutaImagen();
        if (path == null || path.isBlank()) return "";
        int slash = path.lastIndexOf('/');
        String file = (slash >= 0) ? path.substring(slash + 1) : path;
        int dot = file.lastIndexOf('.');
        return (dot >= 0) ? file.substring(0, dot) : file;
    }

    public static Image loadImage(String relativePath) {
        return IMAGE_CACHE.computeIfAbsent(relativePath, p -> {
            URL url = SpriteAnimator.class.getResource(BASE_PATH + p);
            if (url == null) {
                System.err.println("Recurso de imagen no encontrado: " + BASE_PATH + p);
                return null;
            }
            return new Image(url.toExternalForm(), false);
        });
    }

    /**
     * Crea un ImageView animado con el ciclo pixel-art del animal indicado.
     */
    public static AnimatedSprite createAnimalAnimation(Animal animal, double maxWidth, double maxHeight, double fps) {
        ensureMetaLoaded();
        String key = extractKey(animal);
        StripMeta meta = STRIP_META.get(key);
        Image strip = loadImage("imagenes/strips/" + key + "_strip.png");

        ImageView view = new ImageView();
        view.setPreserveRatio(true);
        view.setSmooth(false); // Mantiene nitidez pixel-art

        if (strip == null || meta == null || meta.frames() <= 1) {
            Image portrait = loadImage("imagenes/" + key + ".png");
            view.setImage(portrait);
            view.setFitWidth(maxWidth);
            view.setFitHeight(maxHeight);
            return new AnimatedSprite(view, null);
        }

        view.setImage(strip);
        view.setViewport(new Rectangle2D(0, 0, meta.frameWidth(), meta.frameHeight()));

        // Ajustar tamaño manteniendo relación de aspecto dentro del cuadro máximo
        double scale = Math.min(maxWidth / meta.frameWidth(), maxHeight / meta.frameHeight());
        view.setFitWidth(meta.frameWidth() * scale);
        view.setFitHeight(meta.frameHeight() * scale);

        final int[] frameIdx = {0};
        Timeline timeline = new Timeline(new KeyFrame(Duration.millis(1000.0 / fps), e -> {
            frameIdx[0] = (frameIdx[0] + 1) % meta.frames();
            view.setViewport(new Rectangle2D(
                    frameIdx[0] * meta.frameWidth(), 0,
                    meta.frameWidth(), meta.frameHeight()
            ));
        }));
        timeline.setCycleCount(Animation.INDEFINITE);
        timeline.play();

        return new AnimatedSprite(view, timeline);
    }

    /**
     * Crea una imagen estática (primer fotograma) del animal, ideal para tarjetas e íconos de arrastre.
     */
    public static ImageView createAnimalPortrait(Animal animal, double maxWidth, double maxHeight) {
        String key = extractKey(animal);
        Image img = loadImage("imagenes/" + key + ".png");
        ImageView view = new ImageView(img);
        view.setPreserveRatio(true);
        view.setSmooth(false);
        view.setFitWidth(maxWidth);
        view.setFitHeight(maxHeight);
        return view;
    }

    public static Image getAnimalPortraitImage(Animal animal) {
        return loadImage("imagenes/" + extractKey(animal) + ".png");
    }

    /**
     * Carga las nubes transparentes correspondientes al clima/hora del nivel (1 a 5).
     */
    public static List<Image> loadCloudsForLevel(int nivel) {
        String prefix = switch (nivel) {
            case 1 -> "nubesamanecer";
            case 2 -> "nubesblancas";
            case 3 -> "nubesdoradas";
            case 4 -> "nubesoscuras";
            default -> "nubestormentosas";
        };
        List<Image> clouds = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            Image img = loadImage("imagenes/nubes/" + prefix + "_" + i + ".png");
            if (img != null) clouds.add(img);
        }
        return clouds;
    }
}
