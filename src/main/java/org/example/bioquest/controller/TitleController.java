package org.example.bioquest.controller;

import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.TranslateTransition;
import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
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
import org.example.bioquest.util.EnciclopediaFauna;
import org.example.bioquest.util.ProgresoColeccion;
import org.example.bioquest.util.SpriteAnimator;

import java.util.ArrayList;
import java.util.List;

/**
 * Controlador de la pantalla de título de BioQuest, con nubes animadas, desfile de fauna,
 * música ambiental, instrucciones y álbum de cartas coleccionables desbloqueables.
 */
public class TitleController {

    private static final String FILTER_ALL = "ALL";
    private static final String FILTER_UNLOCKED = "UNLOCKED";
    private static final String FILTER_LOCKED = "LOCKED";

    @FXML private StackPane rootPane;
    @FXML private ImageView bgImageView;
    @FXML private Pane cloudLayer;
    @FXML private VBox logoContainer;
    @FXML private ImageView titleLogoView;
    @FXML private ImageView subtitleLogoView;
    @FXML private Button muteButton;
    @FXML private Button bestiaryButton;
    @FXML private HBox paradeBox;

    @FXML private StackPane howToPlayOverlay;
    @FXML private StackPane bestiaryOverlay;
    @FXML private Label collectionCountBadge;
    @FXML private ProgressBar collectionProgressBar;
    @FXML private HBox bestiaryFilterBar;
    @FXML private TilePane bestiaryGrid;

    // Modal de inspección de carta coleccionable
    @FXML private StackPane cardDetailOverlay;
    @FXML private VBox cardDetailCard;
    @FXML private Label detailNumberLabel;
    @FXML private Label detailRarityLabel;
    @FXML private Label detailGroupLabel;
    @FXML private StackPane detailSpriteStage;
    @FXML private Label detailNameLabel;
    @FXML private Label detailScientificLabel;
    @FXML private Label detailHabitatBadge;
    @FXML private Label detailUicnBadge;
    @FXML private Label detailDescriptionLabel;
    @FXML private Label detailDistributionLabel;
    @FXML private Label detailBiologyLabel;
    @FXML private Label detailThreatsLabel;
    @FXML private Label detailSourceLabel;

    private final List<Animation> activeAnimations = new ArrayList<>();
    private SpriteAnimator.AnimatedSprite detailAnimalAnim;
    private final CatalogoAnimales catalogo = new CatalogoAnimales();
    private Object activeFilter = FILTER_ALL; // FILTER_ALL, FILTER_UNLOCKED, FILTER_LOCKED, o un Habitat

    @FXML
    public void initialize() {
        bgImageView.setImage(SpriteAnimator.loadImage("imagenes/title/bg.jpeg"));
        bgImageView.fitWidthProperty().bind(rootPane.widthProperty());
        bgImageView.fitHeightProperty().bind(rootPane.heightProperty());

        titleLogoView.setImage(SpriteAnimator.loadImage("imagenes/title/title.png"));
        subtitleLogoView.setImage(SpriteAnimator.loadImage("imagenes/title/subtitle.png"));

        TranslateTransition bob = new TranslateTransition(Duration.seconds(2.6), logoContainer);
        bob.setFromY(-5);
        bob.setToY(6);
        bob.setAutoReverse(true);
        bob.setCycleCount(Animation.INDEFINITE);
        bob.setInterpolator(Interpolator.EASE_BOTH);
        bob.play();
        activeAnimations.add(bob);

        setupTitleClouds();
        setupAnimalParade();

        AudioManager audio = AudioManager.getInstance();
        audio.playTitleMusic();
        muteButton.textProperty().bind(
                Bindings.when(audio.mutedProperty()).then("🔇 Música: OFF").otherwise("🔊 Música: ON"));

        ProgresoColeccion coleccion = ProgresoColeccion.getInstance();
        int total = catalogo.getAnimales().size();
        bestiaryButton.textProperty().bind(
                Bindings.format("🃏  Guía de Fauna (%d/%d)", coleccion.cantidadDesbloqueadasProperty(), total));

        buildBestiaryFilters();
        updateCollectionHeader();
        renderBestiary();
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

    private void updateCollectionHeader() {
        int total = catalogo.getAnimales().size();
        int unlocked = ProgresoColeccion.getInstance().getCantidadDesbloqueadas();
        collectionCountBadge.setText(unlocked + " / " + total + " desbloqueadas");
        collectionProgressBar.setProgress(total == 0 ? 0.0 : (double) unlocked / total);
    }

    private void buildBestiaryFilters() {
        bestiaryFilterBar.getChildren().clear();
        bestiaryFilterBar.getChildren().add(createFilterButton("Todas (25)", FILTER_ALL));
        bestiaryFilterBar.getChildren().add(createFilterButton("🔓 Desbloqueadas", FILTER_UNLOCKED));
        bestiaryFilterBar.getChildren().add(createFilterButton("🔒 Por descubrir", FILTER_LOCKED));
        for (Habitat h : Habitat.values()) {
            bestiaryFilterBar.getChildren().add(createFilterButton(h.getNombreVisible(), h));
        }
        refreshFilterStyles();
    }

    private Button createFilterButton(String label, Object filterKey) {
        Button btn = new Button(label);
        btn.setUserData(filterKey);
        btn.getStyleClass().add("filter-pill");
        btn.setOnAction(e -> {
            activeFilter = filterKey;
            refreshFilterStyles();
            renderBestiary();
        });
        return btn;
    }

    private void refreshFilterStyles() {
        for (var node : bestiaryFilterBar.getChildren()) {
            if (node instanceof Button btn) {
                btn.getStyleClass().remove("filter-pill-active");
                if (btn.getUserData().equals(activeFilter)) {
                    btn.getStyleClass().add("filter-pill-active");
                }
            }
        }
    }

    private void renderBestiary() {
        bestiaryGrid.getChildren().clear();
        ProgresoColeccion coleccion = ProgresoColeccion.getInstance();

        List<Animal> source;
        if (activeFilter instanceof Habitat h) {
            source = catalogo.getPorHabitat(h);
        } else {
            source = catalogo.getAnimales();
        }

        int shown = 0;
        for (Animal animal : source) {
            boolean unlocked = coleccion.estaDesbloqueado(animal);
            if (FILTER_UNLOCKED.equals(activeFilter) && !unlocked) continue;
            if (FILTER_LOCKED.equals(activeFilter) && unlocked) continue;

            EnciclopediaFauna.FichaFauna ficha = EnciclopediaFauna.getFicha(animal);
            if (unlocked) {
                bestiaryGrid.getChildren().add(buildUnlockedCard(animal, ficha));
            } else {
                bestiaryGrid.getChildren().add(buildLockedCard(animal, ficha));
            }
            shown++;
        }

        if (shown == 0) {
            Label empty = new Label(FILTER_UNLOCKED.equals(activeFilter)
                    ? "¡Aún no has desbloqueado cartas! Juega una partida y acierta especies para coleccionarlas."
                    : "¡Felicidades! Ya descubriste todas las cartas de esta categoría.");
            empty.setWrapText(true);
            empty.setStyle("-fx-text-fill: #c7ddd0; -fx-font-size: 14px; -fx-padding: 36 20;");
            bestiaryGrid.getChildren().add(empty);
        }
    }

    private VBox buildUnlockedCard(Animal animal, EnciclopediaFauna.FichaFauna ficha) {
        EnciclopediaFauna.RarezaCarta rareza = EnciclopediaFauna.getRareza(animal.getNivelAmenaza());
        ColombiaMapData.AmenazaInfo amenazaInfo = ColombiaMapData.getAmenaza(animal.getNivelAmenaza());

        VBox card = new VBox(7);
        card.getStyleClass().add("encyclopedia-card");
        card.setPrefWidth(226);
        card.setAlignment(Pos.TOP_CENTER);
        card.setStyle("-fx-border-color: " + rareza.colorBorde() + ";");

        // Encabezado de carta: #01 + rareza
        HBox topRow = new HBox(6);
        topRow.setAlignment(Pos.CENTER_LEFT);
        int num = (ficha != null) ? ficha.numeroCarta() : 0;
        Label numLbl = new Label(String.format("#%02d", num));
        numLbl.setStyle("-fx-text-fill: #ffe28a; -fx-font-size: 11px; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label rarityLbl = new Label(rareza.etiqueta());
        rarityLbl.setStyle("-fx-background-color: " + rareza.colorFondoBadge() + "; -fx-text-fill: white; " +
                "-fx-font-size: 9.5px; -fx-font-weight: bold; -fx-padding: 2 6; -fx-background-radius: 6;");
        topRow.getChildren().addAll(numLbl, spacer, rarityLbl);

        // Marco de arte
        StackPane artFrame = new StackPane();
        artFrame.getStyleClass().add("card-art-frame");
        artFrame.setPrefHeight(96);
        artFrame.getChildren().add(SpriteAnimator.createAnimalPortrait(animal, 128, 82));

        // Nombre común y científico
        Label name = new Label(animal.getNombre());
        name.setWrapText(true);
        name.setAlignment(Pos.CENTER);
        name.setStyle("-fx-text-fill: #fff7df; -fx-font-size: 14px; -fx-font-weight: bold; -fx-text-alignment: center;");

        Label sci = new Label(ficha != null ? ficha.nombreCientifico() : "");
        sci.setStyle("-fx-text-fill: #8de6b0; -fx-font-size: 11px; -fx-font-style: italic;");

        // Badges Hábitat + UICN
        HBox badges = new HBox(5);
        badges.setAlignment(Pos.CENTER);

        Label habBadge = new Label("🗺️ " + animal.getHabitat().getNombreVisible());
        habBadge.setStyle("-fx-background-color: rgba(255,255,255,0.11); -fx-text-fill: #e8f5ec; " +
                "-fx-font-size: 10px; -fx-font-weight: bold; -fx-padding: 2 7; -fx-background-radius: 6;");

        Label uicnBadge = new Label(amenazaInfo.codigoUicn());
        uicnBadge.setStyle("-fx-background-color: " + amenazaInfo.hexColor() + "; -fx-text-fill: white; " +
                "-fx-font-size: 10px; -fx-font-weight: bold; -fx-padding: 2 7; -fx-background-radius: 6;");
        badges.getChildren().addAll(habBadge, uicnBadge);

        // Extracto breve
        Label teaser = new Label(animal.getDescripcion());
        teaser.setWrapText(true);
        teaser.setMaxHeight(46);
        teaser.setStyle("-fx-text-fill: #c7ddd0; -fx-font-size: 11px;");

        Label cta = new Label("🔍 Ver ficha científica");
        cta.setStyle("-fx-text-fill: #ffd45c; -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 2 0 0 0;");

        card.getChildren().addAll(topRow, artFrame, name, sci, badges, teaser, cta);
        card.setOnMouseClicked(e -> openCardDetail(animal, ficha));
        return card;
    }

    private VBox buildLockedCard(Animal animal, EnciclopediaFauna.FichaFauna ficha) {
        VBox card = new VBox(8);
        card.getStyleClass().add("encyclopedia-card-locked");
        card.setPrefWidth(226);
        card.setAlignment(Pos.TOP_CENTER);

        HBox topRow = new HBox(6);
        topRow.setAlignment(Pos.CENTER_LEFT);
        int num = (ficha != null) ? ficha.numeroCarta() : 0;
        Label numLbl = new Label(String.format("#%02d", num));
        numLbl.setStyle("-fx-text-fill: #7f968a; -fx-font-size: 11px; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label lockLbl = new Label("🔒 BLOQUEADA");
        lockLbl.setStyle("-fx-background-color: rgba(255,255,255,0.08); -fx-text-fill: #94aba0; " +
                "-fx-font-size: 9.5px; -fx-font-weight: bold; -fx-padding: 2 6; -fx-background-radius: 6;");
        topRow.getChildren().addAll(numLbl, spacer, lockLbl);

        // Silueta misteriosa del sprite
        StackPane artFrame = new StackPane();
        artFrame.getStyleClass().add("card-art-frame-locked");
        artFrame.setPrefHeight(96);

        ImageView silhouette = SpriteAnimator.createAnimalPortrait(animal, 118, 76);
        ColorAdjust darken = new ColorAdjust();
        darken.setBrightness(-1.0);
        silhouette.setEffect(darken);
        silhouette.setOpacity(0.55);

        Label qMark = new Label("?");
        qMark.setStyle("-fx-text-fill: rgba(255, 224, 138, 0.72); -fx-font-size: 32px; -fx-font-weight: bold;");
        artFrame.getChildren().addAll(silhouette, qMark);

        Label unknownTitle = new Label("???");
        unknownTitle.setStyle("-fx-text-fill: #9db2a7; -fx-font-size: 15px; -fx-font-weight: bold;");

        int nivel = (ficha != null) ? ficha.nivelOrigen() : 1;
        Label hint = new Label("Acierta esta especie en el Nivel " + nivel + " para desbloquear su carta coleccionable.");
        hint.setWrapText(true);
        hint.setAlignment(Pos.CENTER);
        hint.setStyle("-fx-text-fill: #7a9186; -fx-font-size: 11.5px; -fx-text-alignment: center;");

        card.getChildren().addAll(topRow, artFrame, unknownTitle, hint);
        return card;
    }

    private void openCardDetail(Animal animal, EnciclopediaFauna.FichaFauna ficha) {
        stopDetailAnimation();
        EnciclopediaFauna.RarezaCarta rareza = EnciclopediaFauna.getRareza(animal.getNivelAmenaza());
        ColombiaMapData.AmenazaInfo amenazaInfo = ColombiaMapData.getAmenaza(animal.getNivelAmenaza());

        cardDetailCard.setStyle("-fx-border-color: " + rareza.colorBorde() + ";");
        int num = (ficha != null) ? ficha.numeroCarta() : 0;
        detailNumberLabel.setText(String.format("CARTA #%02d / 25", num));
        detailRarityLabel.setText(rareza.etiqueta());
        detailRarityLabel.setStyle("-fx-background-color: " + rareza.colorFondoBadge() +
                "; -fx-text-fill: white; -fx-font-size: 12px; -fx-font-weight: bold; -fx-padding: 4 11; -fx-background-radius: 8;");
        detailGroupLabel.setText(ficha != null ? ficha.grupoTaxonomico() : "Fauna de Colombia");

        detailSpriteStage.getChildren().clear();
        detailAnimalAnim = SpriteAnimator.createAnimalAnimation(animal, 200, 150, 6.0);
        detailSpriteStage.getChildren().add(detailAnimalAnim.view());

        detailNameLabel.setText(animal.getNombre());
        detailScientificLabel.setText(ficha != null ? ficha.nombreCientifico() : "");
        detailHabitatBadge.setText("🗺️ Región " + animal.getHabitat().getNombreVisible());
        detailUicnBadge.setText(amenazaInfo.codigoUicn() + " · " + animal.getNivelAmenaza().getNombreVisible());
        detailUicnBadge.setStyle("-fx-background-color: " + amenazaInfo.hexColor() +
                "; -fx-text-fill: white; -fx-font-size: 12.5px; -fx-font-weight: bold; -fx-padding: 6 10; -fx-background-radius: 8;");

        if (ficha != null) {
            detailDescriptionLabel.setText(ficha.descripcionAmpliada());
            detailDistributionLabel.setText(ficha.distribucionColombia());
            detailBiologyLabel.setText(ficha.dietaYBiologia());
            detailThreatsLabel.setText(ficha.amenazas());
            detailSourceLabel.setText(ficha.fuente());
        } else {
            detailDescriptionLabel.setText(animal.getDescripcion());
            detailDistributionLabel.setText("Región " + animal.getHabitat().getNombreVisible() + " de Colombia.");
            detailBiologyLabel.setText("Especie nativa de Colombia.");
            detailThreatsLabel.setText("Pérdida de hábitat.");
            detailSourceLabel.setText("Lista Roja UICN (iucnredlist.org) · SiB Colombia (biodiversidad.co)");
        }

        cardDetailOverlay.setVisible(true);
        cardDetailOverlay.setManaged(true);
    }

    @FXML
    private void onCloseCardDetail() {
        stopDetailAnimation();
        cardDetailOverlay.setVisible(false);
        cardDetailOverlay.setManaged(false);
    }

    @FXML
    private void onResetCollection() {
        ProgresoColeccion.getInstance().reiniciarColeccion();
        updateCollectionHeader();
        renderBestiary();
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
        updateCollectionHeader();
        renderBestiary();
        bestiaryOverlay.setVisible(true);
        bestiaryOverlay.setManaged(true);
    }

    @FXML
    private void onCloseModals() {
        onCloseCardDetail();
        howToPlayOverlay.setVisible(false);
        howToPlayOverlay.setManaged(false);
        bestiaryOverlay.setVisible(false);
        bestiaryOverlay.setManaged(false);
    }

    @FXML
    private void onToggleMute() {
        AudioManager.getInstance().toggleMute();
    }

    private void stopDetailAnimation() {
        if (detailAnimalAnim != null) {
            detailAnimalAnim.stop();
            detailAnimalAnim = null;
        }
    }

    private void stopAnimations() {
        stopDetailAnimation();
        for (Animation anim : activeAnimations) {
            anim.stop();
        }
        activeAnimations.clear();
    }
}
