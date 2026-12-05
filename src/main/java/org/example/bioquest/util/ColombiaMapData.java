package org.example.bioquest.util;

import javafx.scene.paint.Color;
import modelo.Habitat;
import modelo.NivelAmenaza;

import java.util.EnumMap;
import java.util.Map;

/**
 * Metadatos visuales y geográficos de BioQuest: polígonos normalizados (0..1)
 * sobre el mapa pixel-art de Colombia, paleta UICN oficial y ambientación de cada nivel.
 */
public final class ColombiaMapData {

    public record RegionInfo(
            Habitat habitat,
            String subtitulo,
            Color fillColor,
            Color strokeColor,
            double anchorX,
            double anchorY,
            double[] normalizedPolygon
    ) {}

    public record AmenazaInfo(
            NivelAmenaza nivelAmenaza,
            String codigoUicn,
            String descripcionCorta,
            String hexColor,
            String hexBorder
    ) {}

    public record NivelInfo(
            int numero,
            String titulo,
            String ambiente,
            String instruccion,
            String mapaPath
    ) {}

    private static final Map<Habitat, RegionInfo> REGIONES = new EnumMap<>(Habitat.class);
    private static final Map<NivelAmenaza, AmenazaInfo> AMENAZAS = new EnumMap<>(NivelAmenaza.class);

    static {
        REGIONES.put(Habitat.CARIBE, new RegionInfo(
                Habitat.CARIBE,
                "Costas, ciénagas y bosques secos",
                Color.web("#F59E0B", 0.34),
                Color.web("#FDE68A", 0.95),
                0.47, 0.24,
                new double[]{
                        0.34, 0.30, 0.39, 0.21, 0.45, 0.16, 0.54, 0.13,
                        0.62, 0.12, 0.60, 0.18, 0.54, 0.24, 0.51, 0.30,
                        0.45, 0.33, 0.37, 0.34
                }
        ));

        REGIONES.put(Habitat.PACIFICA, new RegionInfo(
                Habitat.PACIFICA,
                "Selva húmeda y océano Pacífico",
                Color.web("#06B6D4", 0.34),
                Color.web("#A5F3FC", 0.95),
                0.29, 0.51,
                new double[]{
                        0.23, 0.34, 0.34, 0.31, 0.37, 0.36, 0.37, 0.46,
                        0.35, 0.56, 0.32, 0.66, 0.30, 0.72, 0.24, 0.68,
                        0.21, 0.55, 0.22, 0.43
                }
        ));

        REGIONES.put(Habitat.ANDINA, new RegionInfo(
                Habitat.ANDINA,
                "Cordilleras, páramos y bosques de niebla",
                Color.web("#A855F7", 0.34),
                Color.web("#E9D5FF", 0.95),
                0.45, 0.49,
                new double[]{
                        0.37, 0.35, 0.45, 0.33, 0.51, 0.29, 0.56, 0.33,
                        0.59, 0.41, 0.53, 0.50, 0.49, 0.59, 0.42, 0.68,
                        0.36, 0.73, 0.31, 0.71, 0.34, 0.59, 0.37, 0.47
                }
        ));

        REGIONES.put(Habitat.ORINOQUIA, new RegionInfo(
                Habitat.ORINOQUIA,
                "Sabanas, ríos y Llanos Orientales",
                Color.web("#EAB308", 0.34),
                Color.web("#FEF08A", 0.95),
                0.66, 0.50,
                new double[]{
                        0.57, 0.38, 0.67, 0.39, 0.79, 0.43, 0.78, 0.52,
                        0.76, 0.58, 0.68, 0.60, 0.56, 0.62, 0.49, 0.59,
                        0.53, 0.50
                }
        ));

        REGIONES.put(Habitat.AMAZONICA, new RegionInfo(
                Habitat.AMAZONICA,
                "Selva tropical y ríos amazónicos",
                Color.web("#22C55E", 0.34),
                Color.web("#BBF7D0", 0.95),
                0.58, 0.76,
                new double[]{
                        0.42, 0.68, 0.49, 0.60, 0.56, 0.62, 0.68, 0.60,
                        0.78, 0.58, 0.81, 0.65, 0.75, 0.69, 0.68, 0.72,
                        0.70, 0.85, 0.68, 0.97, 0.61, 0.91, 0.54, 0.86,
                        0.46, 0.79, 0.37, 0.74
                }
        ));

        AMENAZAS.put(NivelAmenaza.PREOCUPACION_MENOR, new AmenazaInfo(
                NivelAmenaza.PREOCUPACION_MENOR, "LC", "Riesgo bajo", "#16A34A", "#86EFAC"));
        AMENAZAS.put(NivelAmenaza.CASI_AMENAZADO, new AmenazaInfo(
                NivelAmenaza.CASI_AMENAZADO, "NT", "Cercano a amenaza", "#84CC16", "#D9F99D"));
        AMENAZAS.put(NivelAmenaza.VULNERABLE, new AmenazaInfo(
                NivelAmenaza.VULNERABLE, "VU", "Riesgo alto", "#EAB308", "#FEF08A"));
        AMENAZAS.put(NivelAmenaza.EN_PELIGRO, new AmenazaInfo(
                NivelAmenaza.EN_PELIGRO, "EN", "Riesgo muy alto", "#F97316", "#FDBA74"));
        AMENAZAS.put(NivelAmenaza.EN_PELIGRO_CRITICO, new AmenazaInfo(
                NivelAmenaza.EN_PELIGRO_CRITICO, "CR", "Riesgo extremo", "#DC2626", "#FCA5A5"));
    }

    private ColombiaMapData() {}

    public static RegionInfo getRegion(Habitat habitat) {
        return REGIONES.get(habitat);
    }

    public static AmenazaInfo getAmenaza(NivelAmenaza amenaza) {
        return AMENAZAS.get(amenaza);
    }

    public static NivelInfo getNivelInfo(int nivel) {
        return switch (nivel) {
            case 1 -> new NivelInfo(1, "Nivel 1 · Amanecer en Colombia",
                    "Hábitats emblemáticos",
                    "Arrastra el animal (o haz clic en su región) en el mapa y presiona VERIFICAR.",
                    "mapas/nivel1.jpeg");
            case 2 -> new NivelInfo(2, "Nivel 2 · Mañana de Biodiversidad",
                    "Fauna de las cinco regiones",
                    "Ubica cada especie en su región natural de Colombia y presiona VERIFICAR.",
                    "mapas/nivel2.jpeg");
            case 3 -> new NivelInfo(3, "Nivel 3 · Mediodía Endémico",
                    "Especies únicas de Colombia",
                    "Encuentra el hábitat correcto para estas especies singulares y presiona VERIFICAR.",
                    "mapas/nivel3.jpeg");
            case 4 -> new NivelInfo(4, "Nivel 4 · Atardecer de Conservación",
                    "Lista Roja de la UICN",
                    "Clasifica cada animal según su NIVEL DE AMENAZA UICN (arrastra o selecciona) y presiona VERIFICAR.",
                    "mapas/nivel4.jpeg");
            default -> new NivelInfo(5, "Nivel 5 · Tormenta Final",
                    "Desafío maestro: Hábitat + Amenaza",
                    "¡Reto final! Elige el HÁBITAT en el mapa Y el NIVEL DE AMENAZA UICN, luego presiona VERIFICAR.",
                    "mapas/nivel5.jpeg");
        };
    }
}
