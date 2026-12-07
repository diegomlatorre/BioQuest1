package org.example.bioquest.util;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import modelo.Animal;
import modelo.Habitat;
import modelo.NivelAmenaza;

/**
 * Construye las cartas coleccionables BioQuest adaptadas a las 5 regiones naturales de Colombia,
 * con fotografía real Full HD, marco por bioma, barra de título y nivel, línea de clasificación,
 * caja de texto tipo pergamino, sello holográfico de rareza y escudo inferior de Nivel/UICN.
 */
public final class BioQuestCardFactory {

    public record BiomeTheme(
            String frameGradient,
            String barGradient,
            String barBorder,
            String manaOrbColor,
            String biomeSymbol
    ) {}

    private BioQuestCardFactory() {}

    public static BiomeTheme getBiomeTheme(Habitat habitat) {
        return switch (habitat) {
            case AMAZONICA -> new BiomeTheme(
                    "linear-gradient(to bottom, #2f7d4f, #17492d 55%, #0f3320)",
                    "linear-gradient(to bottom, #dfeedc, #b6d6b2)",
                    "#2b663f", "#16a34a", "🌿"
            );
            case PACIFICA -> new BiomeTheme(
                    "linear-gradient(to bottom, #1e6fa6, #11436b 55%, #0b2b47)",
                    "linear-gradient(to bottom, #dbeeff, #adcfe9)",
                    "#1b5a8a", "#0284c7", "🌊"
            );
            case CARIBE -> new BiomeTheme(
                    "linear-gradient(to bottom, #d6942a, #9c5e12 55%, #693c09)",
                    "linear-gradient(to bottom, #fff5dc, #ebd29d)",
                    "#8f5714", "#d97706", "☀️"
            );
            case ORINOQUIA -> new BiomeTheme(
                    "linear-gradient(to bottom, #ba5a27, #833414 55%, #59200b)",
                    "linear-gradient(to bottom, #fae4d4, #e3b99b)",
                    "#7c3416", "#ea580c", "🌾"
            );
            case ANDINA -> new BiomeTheme(
                    "linear-gradient(to bottom, #6f4fa3, #432b6b 55%, #2b1a47)",
                    "linear-gradient(to bottom, #ece3fa, #cbb7e8)",
                    "#4a3073", "#7c3aed", "⛰️"
            );
        };
    }

    /**
     * Construye una carta BioQuest desbloqueada (versión álbum o tamaño grande).
     */
    public static VBox createUnlockedCard(Animal animal, EnciclopediaFauna.FichaFauna ficha, boolean large) {
        BiomeTheme theme = getBiomeTheme(animal.getHabitat());
        ColombiaMapData.AmenazaInfo amenazaInfo = ColombiaMapData.getAmenaza(animal.getNivelAmenaza());
        EnciclopediaFauna.RarezaCarta rareza = EnciclopediaFauna.getRareza(animal.getNivelAmenaza());

        double cardWidth = large ? 330 : 232;
        double artW = large ? 292 : 200;
        double artH = large ? 202 : 136;

        // Marco exterior negro de la carta BioQuest
        VBox outerBorder = new VBox();
        outerBorder.getStyleClass().add(large ? "bq-card-outer-large" : "bq-card-outer");
        outerBorder.setPrefWidth(cardWidth);
        outerBorder.setMaxWidth(cardWidth);
        outerBorder.setMinWidth(cardWidth);

        // Marco interior texturizado del color del bioma
        VBox innerFrame = new VBox(large ? 6 : 4);
        innerFrame.getStyleClass().add("bq-card-inner");
        innerFrame.setStyle("-fx-background-color: " + theme.frameGradient() + ";" +
                "-fx-border-color: " + rareza.colorBorde() + ";");
        innerFrame.setPadding(new Insets(large ? 8 : 6));

        // 1. Barra superior: Nombre + Orbes de Nivel y Bioma
        HBox titleBar = new HBox(5);
        titleBar.setAlignment(Pos.CENTER_LEFT);
        titleBar.getStyleClass().add("bq-pill-bar");
        titleBar.setStyle("-fx-background-color: " + theme.barGradient() + "; -fx-border-color: " + theme.barBorder() + ";");

        Label nameLbl = new Label(animal.getNombre());
        nameLbl.setStyle("-fx-text-fill: #18140f; -fx-font-family: 'Georgia', 'Serif'; " +
                "-fx-font-size: " + (large ? "14.5px" : "11.5px") + "; -fx-font-weight: bold;");
        nameLbl.setMaxWidth(large ? 210 : 136);
        nameLbl.setEllipsisString("…");

        Region spacer1 = new Region();
        HBox.setHgrow(spacer1, Priority.ALWAYS);

        int nivel = (ficha != null) ? ficha.nivelOrigen() : 1;
        Label levelOrb = new Label(String.valueOf(nivel));
        levelOrb.getStyleClass().add("bq-orb");
        levelOrb.setStyle("-fx-background-color: #d6cfc2; -fx-text-fill: #1a1815; -fx-font-size: " + (large ? "11px" : "9.5px") + ";");

        Label biomeOrb = new Label(theme.biomeSymbol());
        biomeOrb.getStyleClass().add("bq-orb");
        biomeOrb.setStyle("-fx-background-color: " + theme.manaOrbColor() + "; -fx-text-fill: white; -fx-font-size: " + (large ? "11px" : "9.5px") + ";");

        titleBar.getChildren().addAll(nameLbl, spacer1, levelOrb, biomeOrb);

        // 2. Ventana de Arte Full HD
        StackPane artFrame = new StackPane();
        artFrame.getStyleClass().add("bq-art-box");
        artFrame.setPrefSize(artW + 4, artH + 4);
        artFrame.setMaxSize(artW + 4, artH + 4);

        ImageView hdArt = SpriteAnimator.createAnimalHdCoverView(animal, artW, artH, 3);
        artFrame.getChildren().add(hdArt);

        // 3. Línea de Tipo: "Especie — Grupo" + Símbolo de categoría UICN
        HBox typeBar = new HBox(5);
        typeBar.setAlignment(Pos.CENTER_LEFT);
        typeBar.getStyleClass().add("bq-pill-bar");
        typeBar.setStyle("-fx-background-color: " + theme.barGradient() + "; -fx-border-color: " + theme.barBorder() + ";");

        String grupo = (ficha != null) ? ficha.grupoTaxonomico().split("·")[0].trim() : "Fauna";
        Label typeLbl = new Label("Especie — " + grupo);
        typeLbl.setStyle("-fx-text-fill: #1c1711; -fx-font-family: 'Georgia', 'Serif'; " +
                "-fx-font-size: " + (large ? "11.5px" : "9.5px") + "; -fx-font-weight: bold;");

        Region spacer2 = new Region();
        HBox.setHgrow(spacer2, Priority.ALWAYS);

        Label rarityGem = new Label(amenazaInfo.codigoUicn());
        rarityGem.setStyle("-fx-background-color: " + amenazaInfo.hexColor() + "; -fx-text-fill: white; " +
                "-fx-font-size: " + (large ? "10px" : "8.5px") + "; -fx-font-weight: bold; " +
                "-fx-padding: 1 6 1 6; -fx-background-radius: 8; -fx-border-color: #1a1815; -fx-border-radius: 8; -fx-border-width: 1;");
        typeBar.getChildren().addAll(typeLbl, spacer2, rarityGem);

        // 4. Caja de Texto Pergamino (Descripción + nombre científico en cursiva)
        VBox textBox = new VBox(large ? 6 : 4);
        textBox.getStyleClass().add("bq-parchment-box");
        textBox.setPrefHeight(large ? 142 : 96);
        textBox.setMinHeight(large ? 142 : 96);

        Label abilityLine = new Label("Hábitat " + animal.getHabitat().getNombreVisible() + " · " + animal.getNivelAmenaza().getNombreVisible());
        abilityLine.setWrapText(true);
        abilityLine.setStyle("-fx-text-fill: #241c12; -fx-font-size: " + (large ? "11.5px" : "9.5px") + "; -fx-font-weight: bold;");

        Label descLbl = new Label(animal.getDescripcion());
        descLbl.setWrapText(true);
        descLbl.setStyle("-fx-text-fill: #2a2217; -fx-font-family: 'Georgia', 'Serif'; -fx-font-size: " + (large ? "11.5px" : "9.5px") + ";");

        Region textSpacer = new Region();
        VBox.setVgrow(textSpacer, Priority.ALWAYS);

        Label flavorLbl = new Label(ficha != null ? "«" + ficha.nombreCientifico() + "»" : "");
        flavorLbl.setWrapText(true);
        flavorLbl.setStyle("-fx-text-fill: #5c4b37; -fx-font-family: 'Georgia', 'Serif'; -fx-font-style: italic; " +
                "-fx-font-size: " + (large ? "11px" : "9px") + "; -fx-border-color: rgba(92,75,55,0.28) transparent transparent transparent; -fx-padding: 3 0 0 0;");

        textBox.getChildren().addAll(abilityLine, descLbl, textSpacer, flavorLbl);

        innerFrame.getChildren().addAll(titleBar, artFrame, typeBar, textBox);

        // 5. Pie de carta BioQuest: Número de coleccionista + Sello holográfico + Escudo UICN/Nivel
        HBox footer = new HBox(6);
        footer.setAlignment(Pos.CENTER_LEFT);
        footer.setPadding(new Insets(4, 6, 3, 6));

        int num = (ficha != null) ? ficha.numeroCarta() : 0;
        Label collectorLbl = new Label(String.format("%03d/025 · CO · BioQuest", num));
        collectorLbl.setStyle("-fx-text-fill: #b8c4bc; -fx-font-size: " + (large ? "10px" : "8.5px") + "; -fx-font-weight: bold;");

        Region fSpacer1 = new Region();
        HBox.setHgrow(fSpacer1, Priority.ALWAYS);

        Node holoStamp = buildHoloStamp(animal.getNivelAmenaza(), large);

        Region fSpacer2 = new Region();
        HBox.setHgrow(fSpacer2, Priority.ALWAYS);

        Label ptBox = new Label(rareza.etiqueta().substring(0, 1) + " " + amenazaInfo.codigoUicn() + "/N" + nivel);
        ptBox.getStyleClass().add("bq-stat-box");
        ptBox.setStyle("-fx-background-color: " + theme.barGradient() + "; -fx-border-color: " + theme.barBorder() + ";" +
                "-fx-font-size: " + (large ? "11px" : "9.5px") + ";");

        footer.getChildren().addAll(collectorLbl, fSpacer1, holoStamp, fSpacer2, ptBox);

        outerBorder.getChildren().addAll(innerFrame, footer);
        return outerBorder;
    }

    /**
     * Construye el reverso misterioso de una carta BioQuest para especies aún no descubiertas.
     */
    public static VBox createLockedCard(Animal animal, EnciclopediaFauna.FichaFauna ficha) {
        VBox outerBorder = new VBox();
        outerBorder.getStyleClass().add("bq-card-locked-outer");
        outerBorder.setPrefWidth(232);
        outerBorder.setMaxWidth(232);
        outerBorder.setMinWidth(232);

        VBox inner = new VBox(8);
        inner.getStyleClass().add("bq-card-locked-inner");
        inner.setAlignment(Pos.CENTER);
        inner.setPadding(new Insets(12, 10, 12, 10));
        inner.setPrefHeight(294);

        int num = (ficha != null) ? ficha.numeroCarta() : 0;
        int nivel = (ficha != null) ? ficha.nivelOrigen() : 1;

        HBox topRow = new HBox(6);
        topRow.setAlignment(Pos.CENTER_LEFT);
        Label numLbl = new Label(String.format("#%02d", num));
        numLbl.setStyle("-fx-text-fill: #c9a75c; -fx-font-size: 10.5px; -fx-font-weight: bold;");
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        Label lockTag = new Label("🔒 NIVEL " + nivel);
        lockTag.setStyle("-fx-background-color: rgba(201,167,92,0.16); -fx-text-fill: #e3c882; " +
                "-fx-font-size: 9px; -fx-font-weight: bold; -fx-padding: 2 7; -fx-background-radius: 8;");
        topRow.getChildren().addAll(numLbl, sp, lockTag);

        StackPane emblem = new StackPane();
        emblem.getStyleClass().add("bq-back-emblem");
        emblem.setPrefSize(166, 134);
        emblem.setMaxSize(166, 134);

        ImageView silhouette = SpriteAnimator.createAnimalPortrait(animal, 118, 82);
        ColorAdjust darken = new ColorAdjust();
        darken.setBrightness(-1.0);
        silhouette.setEffect(darken);
        silhouette.setOpacity(0.55);

        Label qMark = new Label("?");
        qMark.setStyle("-fx-text-fill: rgba(242, 198, 92, 0.85); -fx-font-family: 'Georgia', 'Serif'; -fx-font-size: 38px; -fx-font-weight: bold;");
        emblem.getChildren().addAll(silhouette, qMark);

        Label title = new Label("BIOQUEST");
        title.setStyle("-fx-text-fill: #e7c267; -fx-font-family: 'Georgia', 'Serif'; -fx-font-size: 15px; -fx-font-weight: bold;");

        Label hint = new Label("Acierta esta especie en el Nivel " + nivel + " para revelar su carta BioQuest.");
        hint.setWrapText(true);
        hint.setAlignment(Pos.CENTER);
        hint.setStyle("-fx-text-fill: #98aba1; -fx-font-size: 10.5px; -fx-text-alignment: center;");

        inner.getChildren().addAll(topRow, emblem, title, hint);

        HBox footer = new HBox();
        footer.setAlignment(Pos.CENTER);
        footer.setPadding(new Insets(4, 6, 3, 6));
        Label fLbl = new Label(String.format("%03d/025 · Carta BioQuest", num));
        fLbl.setStyle("-fx-text-fill: #6c7c73; -fx-font-size: 8.5px; -fx-font-weight: bold;");
        footer.getChildren().add(fLbl);

        outerBorder.getChildren().addAll(inner, footer);
        return outerBorder;
    }

    private static Node buildHoloStamp(NivelAmenaza amenaza, boolean large) {
        if (amenaza == NivelAmenaza.PREOCUPACION_MENOR || amenaza == NivelAmenaza.CASI_AMENAZADO) {
            Region empty = new Region();
            empty.setPrefSize(1, 1);
            return empty;
        }
        Region stamp = new Region();
        stamp.getStyleClass().add("bq-holo-stamp");
        double w = large ? 28 : 20;
        double h = large ? 13 : 10;
        stamp.setMinSize(w, h);
        stamp.setPrefSize(w, h);
        stamp.setMaxSize(w, h);
        return stamp;
    }
}
