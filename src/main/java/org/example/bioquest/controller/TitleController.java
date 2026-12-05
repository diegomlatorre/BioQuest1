package org.example.bioquest.controller;

import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.TranslateTransition;
import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import modelo.Animal;
import modelo.CatalogoAnimales;
import modelo.Habitat;
import org.example.bioquest.BioQuestApp;
import org.example.bioquest.util.AudioManager;
import org.example.bioquest.util.ColombiaMapData;
import org.example.bioquest.util.SpriteAnimator;

import java.util.ArrayList;
import java.util.List;

/**
 * Controlador de la pantalla de título de BioQuest, con nubes animadas, desfile de fauna,
 * música ambiental, instrucciones y guía enciclopédica de las 25 especies.
 */
public class TitleController {

    @FXML private StackPane rootPane;
    @FXML private ImageView bgImageView;
    @FXML private Pane cloudLayer;
    @FXML private VBox logoContainer;
    @FXML private ImageView titleLogoView;
    @FXML private ImageView subtitleLogoView;
    @FXML private Button muteButton;
    @FXML private HBox paradeBox;

    @FXML private StackPane howToPlayOverlay;
    @FXML private StackPane bestiaryOverlay;
    @FXML private HBox bestiaryFilterBar;
    @FXML private TilePane bestiaryGrid;

    private final List<Animation> activeAnimations = new ArrayList<>();
    private final CatalogoAnimales catalogo = new CatalogoAnimales();
    private Habitat activeFilter = null; // null = Todas las regiones

    @FXML
    public void initialize() {
        // Ajustar fondo al tamaño de la ventana
        bgImageView.setImage(SpriteAnimator.loadImage("imagenes/title/bg.jpeg"));
        bgImageView.fitWidthProperty().bind(rootPane.widthProperty());
        bgImageView.fitHeightProperty().bind(rootPane.heightProperty());

        // Logo y subtítulo pixel-art
        titleLogoView.setImage(SpriteAnimator.loadImage("imagenes/title/title.png"));
        subtitleLogoView.setImage(SpriteAnimator.loadImage("imagenes/title/subtitle.png"));

        // Efecto flotante suave para el logo
        TranslateTransition bob = new TranslateTransition(Duration.seconds(2.6), logoContainer);
        bob.setFromY(-5);
        bob.setToY(6);
        bob.setAutoReverse(true);
        bob.setCycleCount(Animation.INDEFINITE);
        bob.setInterpolator(Interpolator.EASE_BOTH);
        bob.play();
        activeAnimations.add(bob);

        // Nubes suaves cruzando el cielo
        setupTitleClouds();

        // Desfile animado de 5 animales emblemáticos en la parte inferior
        setupAnimalParade();

        // Música del menú principal
        AudioManager audio = AudioManager.getInstance();
        audio.playTitleMusic();
        muteButton.textProperty().bind(
                Bindings.when(audio.mutedProperty()).then("🔇 Música: OFF").otherwise("🔊 Música: ON"));

        // Preparar filtros de la enciclopedia
        buildBestiaryFilters();
        renderBestiary(null);
    }

    private void setupTitleClouds() {
        List<Image> clouds = SpriteAnimator.loadCloudsForLevel(1);
        double[] yPositions = {36, 95, 155, 62};
        double[] durations = {44, 58, 50, 68};
        double[] widths = {175, 140, 160, 125};

        for (int i = 0; i < clouds.size(); i++) {
            ImageView cv = new ImageView(clouds.get(i));
            cv.setPreserveRatio(true);
            cv.setSmooth(false);
            cv.setFitWidth(widths[i % widths.length]);
            cv.setOpacity(0.82);
            cv.setLayoutY(yPositions[i % yPositions.length]);
            cloudLayer.getChildren().add(cv);

            TranslateTransition drift = new TranslateTransition(Duration.seconds(durations[i % durations.length]), cv);
            drift.setFromX(-240);
            drift.setToX(1480);
            drift.setCycleCount(Animation.INDEFINITE);
            drift.setInterpolator(Interpolator.LINEAR);
            drift.jumpTo(Duration.seconds(i * 11.0));
            drift.play();
            activeAnimations.add(drift);
        }
    }

    private void setupAnimalParade() {
        List<Animal> nivel1 = catalogo.getAnimalesDelNivel(1);
        for (Animal animal : nivel1) {
            SpriteAnimator.AnimatedSprite anim = SpriteAnimator.createAnimalAnimation(animal, 108, 72, 6.0);
            if (anim.timeline() != null) {
                activeAnimations.add(anim.timeline());
            }
            paradeBox.getChildren().add(anim.view());
        }
    }

    private void buildBestiaryFilters() {
        bestiaryFilterBar.getChildren().clear();
        bestiaryFilterBar.getChildren().add(createFilterButton("Todas (25)", null));
        for (Habitat h : Habitat.values()) {
            int count = catalogo.getPorHabitat(h).size();
            bestiaryFilterBar.getChildren().add(createFilterButton(h.getNombreVisible() + " (" + count + ")", h));
        }
        refreshFilterStyles();
    }

    private Button createFilterButton(String label, Habitat filterHabitat) {
        Button btn = new Button(label);
        btn.setUserData(filterHabitat);
        btn.getStyleClass().add("filter-pill");
        btn.setOnAction(e -> {
            activeFilter = filterHabitat;
            refreshFilterStyles();
            renderBestiary(filterHabitat);
        });
        return btn;
    }

    private void refreshFilterStyles() {
        for (var node : bestiaryFilterBar.getChildren()) {
            if (node instanceof Button btn) {
                btn.getStyleClass().remove("filter-pill-active");
                if (btn.getUserData() == activeFilter) {
                    btn.getStyleClass().add("filter-pill-active");
                }
            }
        }
    }

    private void renderBestiary(Habitat filter) {
        bestiaryGrid.getChildren().clear();
        List<Animal> list = (filter == null) ? catalogo.getAnimales() : catalogo.getPorHabitat(filter);

        for (Animal animal : list) {
            VBox card = new VBox(8);
            card.getStyleClass().add("encyclopedia-card");
            card.setPrefWidth(285);
            card.setAlignment(Pos.TOP_CENTER);

            StackPane imgBox = new StackPane();
            imgBox.getStyleClass().add("animal-stage-box");
            imgBox.setPrefHeight(96);
            imgBox.getChildren().add(SpriteAnimator.createAnimalPortrait(animal, 130, 82));

            Label name = new Label(animal.getNombre());
            name.setStyle("-fx-text-fill: #fff7df; -fx-font-size: 15px; -fx-font-weight: bold;");

            ColombiaMapData.AmenazaInfo amenazaInfo = ColombiaMapData.getAmenaza(animal.getNivelAmenaza());
            HBox badges = new HBox(6);
            badges.setAlignment(Pos.CENTER);

            Label habBadge = new Label("🗺️ " + animal.getHabitat().getNombreVisible());
            habBadge.setStyle("-fx-background-color: rgba(255,255,255,0.12); -fx-text-fill: #e8f5ec; " +
                    "-fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 3 8; -fx-background-radius: 6;");

            Label uicnBadge = new Label(amenazaInfo.codigoUicn() + " · " + animal.getNivelAmenaza().getNombreVisible());
            uicnBadge.setStyle("-fx-background-color: " + amenazaInfo.hexColor() + "; -fx-text-fill: white; " +
                    "-fx-font-size: 10.5px; -fx-font-weight: bold; -fx-padding: 3 8; -fx-background-radius: 6;");

            badges.getChildren().addAll(habBadge, uicnBadge);

            Label desc = new Label(animal.getDescripcion());
            desc.setWrapText(true);
            desc.setStyle("-fx-text-fill: #c7ddd0; -fx-font-size: 12px;");

            card.getChildren().addAll(imgBox, name, badges, desc);
            bestiaryGrid.getChildren().add(card);
        }
    }

    @FXML
    private void onPlayClicked() {
        stopAnimations();
        BioQuestApp.showGameScreen();
    }

    @FXML
    private void onPlayFromModal() {
        onCloseModals();
        onPlayClicked();
    }

    @FXML
    private void onHowToPlayClicked() {
        bestiaryOverlay.setVisible(false);
        bestiaryOverlay.setManaged(false);
        howToPlayOverlay.setVisible(true);
        howToPlayOverlay.setManaged(true);
    }

    @FXML
    private void onBestiaryClicked() {
        howToPlayOverlay.setVisible(false);
        howToPlayOverlay.setManaged(false);
        bestiaryOverlay.setVisible(true);
        bestiaryOverlay.setManaged(true);
    }

    @FXML
    private void onCloseModals() {
        howToPlayOverlay.setVisible(false);
        howToPlayOverlay.setManaged(false);
        bestiaryOverlay.setVisible(false);
        bestiaryOverlay.setManaged(false);
    }

    @FXML
    private void onToggleMute() {
        AudioManager.getInstance().toggleMute();
    }

    private void stopAnimations() {
        for (Animation anim : activeAnimations) {
            anim.stop();
        }
        activeAnimations.clear();
    }
}
