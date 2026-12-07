package org.example.bioquest.controller;

import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.DataFormat;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;
import javafx.util.Duration;
import logica.GestorJuego;
import logica.ResultadoValidacion;
import modelo.Animal;
import modelo.CatalogoAnimales;
import modelo.Habitat;
import modelo.NivelAmenaza;
import org.example.bioquest.BioQuestApp;
import org.example.bioquest.util.AudioManager;
import org.example.bioquest.util.ColombiaMapData;
import org.example.bioquest.util.EnciclopediaFauna;
import org.example.bioquest.util.ProgresoColeccion;
import org.example.bioquest.util.SpriteAnimator;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Controlador principal de la escena de juego de BioQuest.
 * Conecta la interfaz gráfica interactiva (mapa de Colombia, drag & drop, UICN, HUD, animaciones)
 * directamente con el modelo de negocio {@link GestorJuego}.
 */
public class GameController {

    private static final double MAP_ASPECT = 1376.0 / 768.0;
    private static final DataFormat ANIMAL_DRAG_FORMAT = new DataFormat("application/x-bioquest-animal");

    // HUD
    @FXML private StackPane rootStack;
    @FXML private Label levelTitleLabel;
    @FXML private Label levelProgressLabel;
    @FXML private HBox heartsBox;
    @FXML private Label timerLabel;
    @FXML private Label bonusLabel;
    @FXML private ProgressBar bonusBar;
    @FXML private Label scoreLabel;
    @FXML private Label cardsCountLabel;
    @FXML private Button muteButton;

    // Mapa central
    @FXML private StackPane stageContainer;
    @FXML private Pane mapCanvas;
    @FXML private ImageView mapImageView;
    @FXML private Pane cloudLayer;
    @FXML private Pane polygonLayer;
    @FXML private Pane placedAnimalsLayer;
    @FXML private Pane pinLayer;

    // Nivel 4 UICN overlay
    @FXML private VBox level4ThreatOverlay;
    @FXML private VBox level4ThreatList;

    // Retroalimentación inferior (errores) y ficha centrada de acierto
    @FXML private HBox feedbackBanner;
    @FXML private Label feedbackTitleLabel;
    @FXML private Label feedbackMessageLabel;
    @FXML private Button feedbackContinueButton;

    @FXML private StackPane successOverlay;
    @FXML private Label successCongratsLabel;
    @FXML private Label successPointsLabel;
    @FXML private Label successTotalScoreLabel;
    @FXML private Label successUnlockLabel;
    @FXML private StackPane successPhotoBox;
    @FXML private Label successAnimalNameLabel;
    @FXML private Label successScientificNameLabel;
    @FXML private Label successDataLabel;
    @FXML private Label successSourceLabel;
    @FXML private Button successContinueButton;

    // Panel derecho
    @FXML private Label instructionLabel;
    @FXML private VBox animalCard;
    @FXML private StackPane animalSpriteStage;
    @FXML private Label animalNameLabel;
    @FXML private Label dragHintLabel;
    @FXML private VBox level5ThreatBox;
    @FXML private VBox level5ThreatList;
    @FXML private Label selectedHabitatLabel;
    @FXML private Label selectedThreatLabel;
    @FXML private Button verifyButton;

    // Modal transición / fin
    @FXML private StackPane modalOverlay;
    @FXML private VBox modalCard;
    @FXML private Label modalBadgeLabel;
    @FXML private Label modalTitleLabel;
    @FXML private Label modalSubtitleLabel;
    @FXML private HBox modalAnimalsBox;
    @FXML private Label modalScoreLabel;
    @FXML private Label modalHeartsLabel;
    @FXML private Button modalPrimaryButton;
    @FXML private Button modalSecondaryButton;

    // Estado del juego
    private final GestorJuego gestor = new GestorJuego();
    private Habitat selectedHabitat;
    private NivelAmenaza selectedAmenaza;
    private boolean awaitingContinue = false;
    private ResultadoValidacion lastResult;
    private int displayedLevel = 1;
    private final List<Animal> completedInCurrentLevel = new ArrayList<>();

    // Temporizador por animal
    private Timeline questionTimer;
    private PauseTransition errorAutoHide;
    private double elapsedSeconds = 0.0;

    // Elementos interactivos del mapa y UICN
    private final Map<Habitat, Polygon> regionPolygons = new EnumMap<>(Habitat.class);
    private final Map<Habitat, Label> regionPins = new EnumMap<>(Habitat.class);
    private final Map<NivelAmenaza, HBox> level4ThreatCards = new EnumMap<>(NivelAmenaza.class);
    private final Map<NivelAmenaza, HBox> level5ThreatCards = new EnumMap<>(NivelAmenaza.class);
    private ImageView previewDropSprite;
    private Habitat previewDropHabitat;

    // Animaciones activas para limpieza ordenada
    private SpriteAnimator.AnimatedSprite currentAnimalAnim;
    private final List<Animation> cloudAnimations = new ArrayList<>();
    private final List<Animation> placedAnimations = new ArrayList<>();
    private final List<Animation> modalAnimations = new ArrayList<>();

    // Tipo de acción del modal
    private enum ModalMode { LEVEL_COMPLETE, VICTORY, GAME_OVER }
    private ModalMode modalMode = ModalMode.LEVEL_COMPLETE;

    @FXML
    public void initialize() {
        setupResponsiveMap();
        buildMapRegions();
        buildThreatSelectors();
        setupAnimalCardDrag();
        setupQuestionTimer();

        AudioManager audio = AudioManager.getInstance();
        muteButton.textProperty().bind(
                Bindings.when(audio.mutedProperty()).then("🔇").otherwise("🔊"));

        ProgresoColeccion coleccion = ProgresoColeccion.getInstance();
        cardsCountLabel.textProperty().bind(
                Bindings.format("🃏 %d/%d", coleccion.cantidadDesbloqueadasProperty(),
                        gestor.getCatalogo().getAnimales().size()));

        startLevelVisuals(1);
        loadCurrentAnimal();
    }

    /**
     * Escala el contenedor 16:9 del mapa de Colombia dentro del área central disponible
     * para que los polígonos y pines coincidan con precisión en cualquier resolución.
     */
    private void setupResponsiveMap() {
        Runnable relayout = () -> {
            double availW = stageContainer.getWidth();
            double availH = stageContainer.getHeight();
            if (availW <= 10 || availH <= 10) return;

            double w = availW;
            double h = w / MAP_ASPECT;
            if (h > availH) {
                h = availH;
                w = h * MAP_ASPECT;
            }
            mapCanvas.setMinSize(w, h);
            mapCanvas.setPrefSize(w, h);
            mapCanvas.setMaxSize(w, h);

            mapImageView.setFitWidth(w);
            mapImageView.setFitHeight(h);

            updateMapGeometry(w, h);
        };

        stageContainer.widthProperty().addListener((o, ov, nv) -> relayout.run());
        stageContainer.heightProperty().addListener((o, ov, nv) -> relayout.run());
    }

    private void buildMapRegions() {
        polygonLayer.getChildren().clear();
        pinLayer.getChildren().clear();
        regionPolygons.clear();
        regionPins.clear();

        for (Habitat habitat : Habitat.values()) {
            ColombiaMapData.RegionInfo info = ColombiaMapData.getRegion(habitat);

            Polygon poly = new Polygon();
            poly.setFill(Color.TRANSPARENT);
            poly.setStroke(Color.TRANSPARENT);
            poly.setStrokeWidth(2.5);
            poly.setCursor(javafx.scene.Cursor.HAND);

            Label pin = new Label(habitat.getNombreVisible());
            pin.getStyleClass().add("region-pin");
            Tooltip.install(pin, new Tooltip(habitat.getNombreVisible() + " — " + info.subtitulo()));
            Tooltip.install(poly, new Tooltip(habitat.getNombreVisible() + " — " + info.subtitulo()));

            // Interacción por clic
            poly.setOnMouseClicked(e -> selectHabitat(habitat));
            pin.setOnMouseClicked(e -> selectHabitat(habitat));

            // Hover visual
            Runnable hoverOn = () -> {
                if (isMapInteractive() && !awaitingContinue && selectedHabitat != habitat) {
                    poly.setFill(info.fillColor());
                    poly.setStroke(info.strokeColor());
                }
            };
            Runnable hoverOff = () -> refreshRegionVisuals();
            poly.setOnMouseEntered(e -> hoverOn.run());
            poly.setOnMouseExited(e -> hoverOff.run());
            pin.setOnMouseEntered(e -> hoverOn.run());
            pin.setOnMouseExited(e -> hoverOff.run());

            // Drag & Drop sobre el polígono y el pin
            installHabitatDropTarget(poly, habitat);
            installHabitatDropTarget(pin, habitat);

            regionPolygons.put(habitat, poly);
            regionPins.put(habitat, pin);
            polygonLayer.getChildren().add(poly);
            pinLayer.getChildren().add(pin);
        }
    }

    private void installHabitatDropTarget(Node target, Habitat habitat) {
        target.setOnDragOver(event -> {
            if (isMapInteractive() && !awaitingContinue && event.getDragboard().hasContent(ANIMAL_DRAG_FORMAT)) {
                event.acceptTransferModes(TransferMode.MOVE);
            }
            event.consume();
        });

        target.setOnDragEntered(event -> {
            if (isMapInteractive() && !awaitingContinue && event.getDragboard().hasContent(ANIMAL_DRAG_FORMAT)) {
                Polygon poly = regionPolygons.get(habitat);
                Label pin = regionPins.get(habitat);
                poly.setFill(Color.web("#4ade80", 0.45));
                poly.setStroke(Color.web("#bbf7d0", 0.98));
                if (!pin.getStyleClass().contains("region-pin-dragover")) {
                    pin.getStyleClass().add("region-pin-dragover");
                }
            }
            event.consume();
        });

        target.setOnDragExited(event -> {
            Label pin = regionPins.get(habitat);
            pin.getStyleClass().remove("region-pin-dragover");
            refreshRegionVisuals();
            event.consume();
        });

        target.setOnDragDropped(event -> {
            boolean success = false;
            if (isMapInteractive() && !awaitingContinue && event.getDragboard().hasContent(ANIMAL_DRAG_FORMAT)) {
                selectHabitat(habitat);
                success = true;
            }
            event.setDropCompleted(success);
            event.consume();
        });
    }

    private void updateMapGeometry(double w, double h) {
        for (Habitat habitat : Habitat.values()) {
            ColombiaMapData.RegionInfo info = ColombiaMapData.getRegion(habitat);
            Polygon poly = regionPolygons.get(habitat);
            poly.getPoints().clear();
            double[] norm = info.normalizedPolygon();
            for (int i = 0; i < norm.length; i += 2) {
                poly.getPoints().addAll(norm[i] * w, norm[i + 1] * h);
            }

            Label pin = regionPins.get(habitat);
            pin.applyCss();
            pin.autosize();
            double pw = pin.prefWidth(-1);
            double ph = pin.prefHeight(-1);
            pin.setLayoutX(info.anchorX() * w - pw / 2.0);
            pin.setLayoutY(info.anchorY() * h - ph / 2.0);
        }

        // Reposicionar vista previa del animal arrastrado/seleccionado
        repositionPreviewSprite();
        // Reposicionar animales ya ubicados en el mapa
        repositionPlacedAnimals();
    }

    private void buildThreatSelectors() {
        level4ThreatList.getChildren().clear();
        level5ThreatList.getChildren().clear();
        level4ThreatCards.clear();
        level5ThreatCards.clear();

        for (NivelAmenaza amenaza : NivelAmenaza.values()) {
            HBox card4 = createThreatCard(amenaza, false);
            level4ThreatCards.put(amenaza, card4);
            level4ThreatList.getChildren().add(card4);

            HBox card5 = createThreatCard(amenaza, true);
            level5ThreatCards.put(amenaza, card5);
            level5ThreatList.getChildren().add(card5);
        }
    }

    private HBox createThreatCard(NivelAmenaza amenaza, boolean compact) {
        ColombiaMapData.AmenazaInfo info = ColombiaMapData.getAmenaza(amenaza);

        HBox card = new HBox(compact ? 8 : 12);
        card.setAlignment(Pos.CENTER_LEFT);
        card.getStyleClass().add("threat-card");
        if (compact) {
            card.setStyle("-fx-padding: 5 9 5 9;");
        }

        Label codeBadge = new Label(info.codigoUicn());
        codeBadge.getStyleClass().add("uicn-code-badge");
        codeBadge.setStyle("-fx-background-color: " + info.hexColor() + ";" +
                (compact ? "-fx-font-size: 11px; -fx-padding: 2 7; -fx-min-width: 32;" : ""));

        VBox textBox = new VBox(compact ? 0 : 2);
        Label title = new Label(amenaza.getNombreVisible());
        title.getStyleClass().add("threat-title");
        if (compact) {
            title.setStyle("-fx-font-size: 12px;");
        }
        textBox.getChildren().add(title);

        if (!compact) {
            Label sub = new Label(info.descripcionCorta());
            sub.getStyleClass().add("threat-sub");
            textBox.getChildren().add(sub);
        }

        card.getChildren().addAll(codeBadge, textBox);

        // Clic para seleccionar
        card.setOnMouseClicked(e -> selectAmenaza(amenaza));

        // Drag & Drop sobre la tarjeta UICN
        card.setOnDragOver(event -> {
            if (isThreatInteractive() && !awaitingContinue && event.getDragboard().hasContent(ANIMAL_DRAG_FORMAT)) {
                event.acceptTransferModes(TransferMode.MOVE);
            }
            event.consume();
        });
        card.setOnDragEntered(event -> {
            if (isThreatInteractive() && !awaitingContinue && event.getDragboard().hasContent(ANIMAL_DRAG_FORMAT)) {
                if (!card.getStyleClass().contains("threat-card-dragover")) {
                    card.getStyleClass().add("threat-card-dragover");
                }
            }
            event.consume();
        });
        card.setOnDragExited(event -> {
            card.getStyleClass().remove("threat-card-dragover");
            event.consume();
        });
        card.setOnDragDropped(event -> {
            boolean ok = false;
            if (isThreatInteractive() && !awaitingContinue && event.getDragboard().hasContent(ANIMAL_DRAG_FORMAT)) {
                selectAmenaza(amenaza);
                ok = true;
            }
            card.getStyleClass().remove("threat-card-dragover");
            event.setDropCompleted(ok);
            event.consume();
        });

        return card;
    }

    private void setupAnimalCardDrag() {
        attachAnimalDragSource(animalCard, false);
    }

    /**
     * Habilita arrastrar el animal actual desde un nodo (la tarjeta lateral o el sprite ya colocado en el mapa).
     */
    private void attachAnimalDragSource(Node source, boolean isMapPreview) {
        source.setOnDragDetected(event -> {
            Animal actual = gestor.getAnimalActual();
            if (actual == null || awaitingContinue) return;
            if (feedbackBanner.isVisible()) {
                hideFeedbackBanner();
            }

            if (isMapPreview) {
                source.setOpacity(0.28);
            }

            Dragboard db = source.startDragAndDrop(TransferMode.MOVE);
            ClipboardContent content = new ClipboardContent();
            content.put(ANIMAL_DRAG_FORMAT, actual.getNombre());
            db.setContent(content);

            Image portrait = SpriteAnimator.getAnimalPortraitImage(actual);
            if (portrait != null) {
                double scale = Math.min(1.0, 96.0 / Math.max(portrait.getWidth(), portrait.getHeight()));
                ImageView snapshotView = new ImageView(portrait);
                snapshotView.setPreserveRatio(true);
                snapshotView.setSmooth(false);
                snapshotView.setFitWidth(portrait.getWidth() * scale);
                snapshotView.setFitHeight(portrait.getHeight() * scale);
                javafx.scene.SnapshotParameters sp = new javafx.scene.SnapshotParameters();
                sp.setFill(Color.TRANSPARENT);
                Image dragImg = snapshotView.snapshot(sp, null);
                db.setDragView(dragImg, dragImg.getWidth() / 2.0, dragImg.getHeight() / 2.0);
            }
            event.consume();
        });

        if (isMapPreview) {
            source.setOnDragDone(event -> {
                if (source == previewDropSprite) {
                    source.setOpacity(0.95);
                }
                event.consume();
            });
        }
    }

    private void setupQuestionTimer() {
        questionTimer = new Timeline(new KeyFrame(Duration.millis(100), e -> {
            elapsedSeconds += 0.1;
            updateTimerUI();
        }));
        questionTimer.setCycleCount(Animation.INDEFINITE);
    }

    private void startLevelVisuals(int nivel) {
        displayedLevel = nivel;
        completedInCurrentLevel.clear();
        clearPlacedAnimals();

        ColombiaMapData.NivelInfo info = ColombiaMapData.getNivelInfo(nivel);
        levelTitleLabel.setText(info.titulo());
        instructionLabel.setText(info.instruccion());

        // Fondo de mapa correspondiente al nivel
        mapImageView.setImage(SpriteAnimator.loadImage(info.mapaPath()));

        // Nubes acordes al clima/hora del nivel
        setupLevelClouds(nivel);

        // Música de fondo del nivel
        AudioManager.getInstance().playLevelMusic(nivel);

        // Visibilidad de controles según el tipo de nivel
        boolean showMapControls = (nivel != 4);
        polygonLayer.setVisible(showMapControls);
        polygonLayer.setManaged(showMapControls);
        pinLayer.setVisible(showMapControls);
        pinLayer.setManaged(showMapControls);

        boolean showLevel4 = (nivel == 4);
        level4ThreatOverlay.setVisible(showLevel4);
        level4ThreatOverlay.setManaged(showLevel4);

        boolean showLevel5 = (nivel == 5);
        level5ThreatBox.setVisible(showLevel5);
        level5ThreatBox.setManaged(showLevel5);

        selectedHabitatLabel.setVisible(nivel != 4);
        selectedHabitatLabel.setManaged(nivel != 4);
        selectedThreatLabel.setVisible(nivel >= 4);
        selectedThreatLabel.setManaged(nivel >= 4);

        if (nivel <= 3) {
            dragHintLabel.setText("✋ Arrastra al mapa o haz clic en una región");
        } else if (nivel == 4) {
            dragHintLabel.setText("✋ Arrastra a una categoría UICN o haz clic");
        } else {
            dragHintLabel.setText("✋ Elige región en el mapa + categoría UICN");
        }
    }

    private void setupLevelClouds(int nivel) {
        for (Animation a : cloudAnimations) a.stop();
        cloudAnimations.clear();
        cloudLayer.getChildren().clear();

        List<Image> clouds = SpriteAnimator.loadCloudsForLevel(nivel);
        double[] yNorms = {0.04, 0.11, 0.19, 0.08};
        double[] speeds = {46, 60, 52, 70};
        double[] widths = {145, 118, 130, 108};

        for (int i = 0; i < clouds.size(); i++) {
            ImageView cv = new ImageView(clouds.get(i));
            cv.setPreserveRatio(true);
            cv.setSmooth(false);
            cv.setFitWidth(widths[i % widths.length]);
            cv.setOpacity(nivel == 5 ? 0.90 : 0.72);
            final double yFrac = yNorms[i % yNorms.length];
            cv.layoutYProperty().bind(mapCanvas.heightProperty().multiply(yFrac));
            cloudLayer.getChildren().add(cv);

            TranslateTransition tt = new TranslateTransition(Duration.seconds(speeds[i % speeds.length]), cv);
            tt.setFromX(-180);
            tt.setToX(1200);
            tt.setCycleCount(Animation.INDEFINITE);
            tt.setInterpolator(Interpolator.LINEAR);
            tt.jumpTo(Duration.seconds(i * 12.0));
            tt.play();
            cloudAnimations.add(tt);
        }
    }

    private void loadCurrentAnimal() {
        Animal actual = gestor.getAnimalActual();
        if (actual == null) return;

        awaitingContinue = false;
        selectedHabitat = null;
        selectedAmenaza = null;
        clearPreviewDropSprite();
        hideFeedbackBanner();

        // Actualizar HUD
        ColombiaMapData.NivelInfo info = ColombiaMapData.getNivelInfo(displayedLevel);
        levelProgressLabel.setText("Especie " + (gestor.getIndiceAnimalActual() + 1) +
                " de " + CatalogoAnimales.ANIMALES_POR_NIVEL + " · " + info.ambiente());
        updateHeartsUI();
        scoreLabel.setText(String.valueOf(gestor.getPuntajeTotal()));

        // Animar sprite del animal actual
        if (currentAnimalAnim != null) {
            currentAnimalAnim.stop();
        }
        animalSpriteStage.getChildren().clear();
        currentAnimalAnim = SpriteAnimator.createAnimalAnimation(actual, 220, 122, 6.0);
        animalSpriteStage.getChildren().add(currentAnimalAnim.view());
        animalNameLabel.setText(actual.getNombre());

        // Reiniciar selección y temporizador
        refreshRegionVisuals();
        refreshThreatVisuals();
        updateSelectionSummary();
        updateVerifyButtonState();

        elapsedSeconds = 0.0;
        updateTimerUI();
        questionTimer.playFromStart();
    }

    private void selectHabitat(Habitat habitat) {
        if (!isMapInteractive() || awaitingContinue) return;
        if (feedbackBanner.isVisible()) {
            hideFeedbackBanner();
        }
        this.selectedHabitat = habitat;
        showPreviewDropSprite(habitat);
        refreshRegionVisuals();
        updateSelectionSummary();
        updateVerifyButtonState();
    }

    private void selectAmenaza(NivelAmenaza amenaza) {
        if (!isThreatInteractive() || awaitingContinue) return;
        if (feedbackBanner.isVisible()) {
            hideFeedbackBanner();
        }
        this.selectedAmenaza = amenaza;
        refreshThreatVisuals();
        updateSelectionSummary();
        updateVerifyButtonState();
    }

    private void showPreviewDropSprite(Habitat habitat) {
        clearPreviewDropSprite();
        Animal actual = gestor.getAnimalActual();
        if (actual == null) return;

        previewDropHabitat = habitat;
        previewDropSprite = SpriteAnimator.createAnimalPortrait(actual, 78, 62);
        previewDropSprite.setOpacity(0.95);
        previewDropSprite.setPickOnBounds(true);
        previewDropSprite.setCursor(javafx.scene.Cursor.OPEN_HAND);
        previewDropSprite.setStyle("-fx-effect: dropshadow(gaussian, rgba(255, 226, 120, 0.95), 12, 0.45, 0, 0);");
        Tooltip.install(previewDropSprite, new Tooltip("Arrastra a otra región para cambiar su ubicación"));
        attachAnimalDragSource(previewDropSprite, true);
        installHabitatDropTarget(previewDropSprite, habitat);
        pinLayer.getChildren().add(previewDropSprite);
        repositionPreviewSprite();
    }

    private void repositionPreviewSprite() {
        if (previewDropSprite == null || previewDropHabitat == null) return;
        double w = mapCanvas.getPrefWidth();
        double h = mapCanvas.getPrefHeight();
        if (w <= 0 || h <= 0) return;

        ColombiaMapData.RegionInfo info = ColombiaMapData.getRegion(previewDropHabitat);
        previewDropSprite.setLayoutX(info.anchorX() * w - previewDropSprite.getFitWidth() / 2.0);
        previewDropSprite.setLayoutY(info.anchorY() * h - previewDropSprite.getFitHeight() - 10);
    }

    private void clearPreviewDropSprite() {
        if (previewDropSprite != null) {
            pinLayer.getChildren().remove(previewDropSprite);
            placedAnimalsLayer.getChildren().remove(previewDropSprite);
            previewDropSprite = null;
            previewDropHabitat = null;
        }
    }

    private void placeConfirmedAnimalOnMap(Animal animal) {
        if (displayedLevel == 4) return;
        Habitat h = animal.getHabitat();
        SpriteAnimator.AnimatedSprite anim = SpriteAnimator.createAnimalAnimation(animal, 76, 58, 5.5);
        ImageView view = anim.view();
        view.setUserData(h);
        view.setStyle("-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.7), 6, 0.3, 0, 2);");
        placedAnimalsLayer.getChildren().add(view);
        if (anim.timeline() != null) {
            placedAnimations.add(anim.timeline());
        }
        repositionPlacedAnimals();

        // Pequeño rebote de aparición
        ScaleTransition pop = new ScaleTransition(Duration.millis(260), view);
        pop.setFromX(0.3);
        pop.setFromY(0.3);
        pop.setToX(1.0);
        pop.setToY(1.0);
        pop.setInterpolator(Interpolator.EASE_OUT);
        pop.play();
    }

    private void repositionPlacedAnimals() {
        double w = mapCanvas.getPrefWidth();
        double h = mapCanvas.getPrefHeight();
        if (w <= 0 || h <= 0) return;

        for (Node node : placedAnimalsLayer.getChildren()) {
            if (node == previewDropSprite) continue;
            if (node instanceof ImageView iv && iv.getUserData() instanceof Habitat habitat) {
                ColombiaMapData.RegionInfo info = ColombiaMapData.getRegion(habitat);
                iv.setLayoutX(info.anchorX() * w - iv.getFitWidth() / 2.0);
                iv.setLayoutY(info.anchorY() * h - iv.getFitHeight() - 14);
            }
        }
    }

    private void clearPlacedAnimals() {
        clearPreviewDropSprite();
        for (Animation a : placedAnimations) a.stop();
        placedAnimations.clear();
        placedAnimalsLayer.getChildren().clear();
    }

    @FXML
    private void onVerifyClicked() {
        if (awaitingContinue) return;
        Animal respondido = gestor.getAnimalActual();
        if (respondido == null) return;

        questionTimer.stop();
        ResultadoValidacion res = gestor.verificarRespuesta(selectedHabitat, selectedAmenaza, elapsedSeconds);
        lastResult = res;

        updateHeartsUI();
        scoreLabel.setText(String.valueOf(res.getPuntajeTotal()));

        if (res.isAcierto()) {
            clearPreviewDropSprite();
            completedInCurrentLevel.add(respondido);
            placeConfirmedAnimalOnMap(respondido);
            animatePop(scoreLabel);

            boolean nuevaCarta = ProgresoColeccion.getInstance().desbloquear(respondido);
            if (nuevaCarta) {
                animatePop(cardsCountLabel);
            }

            awaitingContinue = true;
            verifyButton.setDisable(true);
            showFeedbackBanner(true, res, respondido, nuevaCarta);
        } else {
            animateShake(heartsBox);
            animateShake(animalCard);

            if (res.isGameOver()) {
                awaitingContinue = true;
                verifyButton.setDisable(true);
                clearPreviewDropSprite();
                showEndModal(ModalMode.GAME_OVER);
            } else {
                // Limpiar la selección errada para que pueda intentar de nuevo inmediatamente
                selectedHabitat = null;
                selectedAmenaza = null;
                clearPreviewDropSprite();
                refreshRegionVisuals();
                refreshThreatVisuals();
                updateSelectionSummary();
                updateVerifyButtonState();

                showFeedbackBanner(false, res, respondido, false);
                questionTimer.play();
            }
        }
    }

    private void showFeedbackBanner(boolean ok, ResultadoValidacion res, Animal animal, boolean nuevaCarta) {
        cancelErrorAutoHide();

        if (ok) {
            hideErrorBanner();
            EnciclopediaFauna.FichaFauna ficha = EnciclopediaFauna.getFicha(animal);

            // 1. Felicitación
            successCongratsLabel.setText("✨ ¡Excelente! ¡Respuesta correcta!");

            // 2. Puntaje + insignia de nueva carta BioQuest
            successPointsLabel.setText("+" + res.getPuntosObtenidos() + " pts");
            successTotalScoreLabel.setText("Total: " + res.getPuntajeTotal() + " pts");
            successUnlockLabel.setVisible(nuevaCarta);
            successUnlockLabel.setManaged(nuevaCarta);

            // 3. Recuadro del animal HD grande y centrado
            successPhotoBox.getChildren().setAll(SpriteAnimator.createAnimalHdCoverView(animal, 376, 214, 10));

            // 4. Nombre del animal + nombre científico
            successAnimalNameLabel.setText(animal.getNombre());
            if (ficha != null && !ficha.nombreCientifico().isBlank()) {
                successScientificNameLabel.setText(ficha.nombreCientifico());
                successScientificNameLabel.setVisible(true);
                successScientificNameLabel.setManaged(true);
            } else {
                successScientificNameLabel.setVisible(false);
                successScientificNameLabel.setManaged(false);
            }

            // 5. Datos del animal
            successDataLabel.setText(ficha != null ? ficha.descripcionAmpliada() : res.getMensaje());
            if (ficha != null) {
                successSourceLabel.setText("Fuente: " + ficha.fuente());
                successSourceLabel.setVisible(true);
                successSourceLabel.setManaged(true);
            } else {
                successSourceLabel.setVisible(false);
                successSourceLabel.setManaged(false);
            }

            if (res.isJuegoCompletado()) {
                successContinueButton.setText("🏆 Ver resultados →");
            } else if (res.isNivelCompletado()) {
                successContinueButton.setText("🎉 Completar nivel →");
            } else {
                successContinueButton.setText("Siguiente especie →");
            }

            successOverlay.setVisible(true);
            successOverlay.setManaged(true);
        } else {
            hideSuccessOverlay();
            feedbackBanner.getStyleClass().removeAll("feedback-banner-ok", "feedback-banner-err");
            feedbackBanner.getStyleClass().add("feedback-banner-err");
            feedbackTitleLabel.setText("💔 ¡Casi! Intenta de nuevo");
            feedbackMessageLabel.setText(res.getMensaje());
            feedbackContinueButton.setText("✕ Intentar de nuevo");
            feedbackContinueButton.setVisible(true);
            feedbackContinueButton.setManaged(true);
            feedbackBanner.setOnMouseClicked(e -> hideFeedbackBanner());

            feedbackBanner.setVisible(true);
            feedbackBanner.setManaged(true);

            errorAutoHide = new PauseTransition(Duration.seconds(3.5));
            errorAutoHide.setOnFinished(e -> hideFeedbackBanner());
            errorAutoHide.play();
        }
    }

    private void hideFeedbackBanner() {
        hideErrorBanner();
        hideSuccessOverlay();
    }

    private void hideErrorBanner() {
        cancelErrorAutoHide();
        feedbackBanner.setOnMouseClicked(null);
        feedbackBanner.setVisible(false);
        feedbackBanner.setManaged(false);
    }

    private void hideSuccessOverlay() {
        successOverlay.setVisible(false);
        successOverlay.setManaged(false);
    }

    private void cancelErrorAutoHide() {
        if (errorAutoHide != null) {
            errorAutoHide.stop();
            errorAutoHide = null;
        }
    }

    @FXML
    private void onFeedbackContinue() {
        if (lastResult == null || !lastResult.isAcierto()) {
            hideFeedbackBanner();
            return;
        }
        hideFeedbackBanner();

        if (lastResult.isJuegoCompletado()) {
            showEndModal(ModalMode.VICTORY);
        } else if (lastResult.isNivelCompletado()) {
            showEndModal(ModalMode.LEVEL_COMPLETE);
        } else {
            loadCurrentAnimal();
        }
    }

    private void showEndModal(ModalMode mode) {
        this.modalMode = mode;
        clearModalAnimations();
        modalCard.getStyleClass().removeAll("modal-card-success", "modal-card-error");

        modalScoreLabel.setText(gestor.getPuntajeTotal() + " pts");
        modalHeartsLabel.setText(buildHeartsText(gestor.getVidasRestantes()));

        if (mode == ModalMode.LEVEL_COMPLETE) {
            modalCard.getStyleClass().add("modal-card-success");
            modalBadgeLabel.setText("NIVEL " + displayedLevel + " COMPLETADO");
            modalTitleLabel.setText("¡Gran trabajo, explorador!");
            modalSubtitleLabel.setText("Clasificaste correctamente a las 5 especies del nivel " + displayedLevel +
                    ". ¡Tus 3 corazones han sido restaurados para el Nivel " + gestor.getNivelActual() + "!");
            modalPrimaryButton.setText("Avanzar al Nivel " + gestor.getNivelActual() + " →");
            populateModalAnimals(completedInCurrentLevel);
        } else if (mode == ModalMode.VICTORY) {
            modalCard.getStyleClass().add("modal-card-success");
            modalBadgeLabel.setText("🏆 ¡AVENTURA COMPLETADA!");
            modalTitleLabel.setText("¡Maestro de la Fauna Colombiana!");
            modalSubtitleLabel.setText("Completaste los 5 niveles y protegiste las 25 especies de Colombia. ¡Felicidades!");
            modalPrimaryButton.setText("🔄 Jugar de nuevo");
            populateModalAnimals(completedInCurrentLevel);
        } else {
            modalCard.getStyleClass().add("modal-card-error");
            modalBadgeLabel.setText("FIN DE LA PARTIDA");
            modalTitleLabel.setText("¡Game Over!");
            modalSubtitleLabel.setText("Te quedaste sin corazones en el Nivel " + displayedLevel +
                    ". ¡Puedes intentarlo de nuevo y superar tu puntaje!");
            modalPrimaryButton.setText("🔄 Reintentar aventura");
            modalAnimalsBox.getChildren().clear();
        }

        modalOverlay.setVisible(true);
        modalOverlay.setManaged(true);
    }

    private void populateModalAnimals(List<Animal> animals) {
        modalAnimalsBox.getChildren().clear();
        for (Animal a : animals) {
            SpriteAnimator.AnimatedSprite anim = SpriteAnimator.createAnimalAnimation(a, 82, 62, 6.0);
            if (anim.timeline() != null) {
                modalAnimations.add(anim.timeline());
            }
            VBox item = new VBox(3, anim.view());
            item.setAlignment(Pos.CENTER);
            Label lbl = new Label(a.getNombre());
            lbl.setStyle("-fx-text-fill: #d8eadf; -fx-font-size: 10.5px;");
            lbl.setMaxWidth(96);
            lbl.setWrapText(true);
            lbl.setAlignment(Pos.CENTER);
            item.getChildren().add(lbl);
            modalAnimalsBox.getChildren().add(item);
        }
    }

    @FXML
    private void onModalPrimaryAction() {
        modalOverlay.setVisible(false);
        modalOverlay.setManaged(false);
        clearModalAnimations();

        if (modalMode == ModalMode.LEVEL_COMPLETE) {
            startLevelVisuals(gestor.getNivelActual());
            loadCurrentAnimal();
        } else {
            gestor.reiniciarPartida();
            startLevelVisuals(1);
            loadCurrentAnimal();
        }
    }

    @FXML
    private void onBackToTitle() {
        cleanup();
        BioQuestApp.showTitleScreen();
    }

    @FXML
    private void onToggleMute() {
        AudioManager.getInstance().toggleMute();
    }

    private void updateHeartsUI() {
        heartsBox.getChildren().clear();
        int vidas = gestor.getVidasRestantes();
        for (int i = 0; i < GestorJuego.VIDAS_INICIALES; i++) {
            Label heart = new Label("♥");
            heart.getStyleClass().add(i < vidas ? "heart-full" : "heart-empty");
            heartsBox.getChildren().add(heart);
        }
    }

    private String buildHeartsText(int vidas) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < GestorJuego.VIDAS_INICIALES; i++) {
            if (i > 0) sb.append(' ');
            sb.append(i < vidas ? "♥" : "♡");
        }
        return sb.toString();
    }

    private void updateTimerUI() {
        timerLabel.setText(String.format("⏱ %.1f s", elapsedSeconds));
        int currentPoints = gestor.calcularPuntaje(elapsedSeconds);
        int bonus = currentPoints - GestorJuego.PUNTOS_BASE_ACIERTO;
        bonusLabel.setText("+" + bonus + " bonus");

        double ratio = Math.max(0.0, (GestorJuego.TIEMPO_REFERENCIA_SEGUNDOS - elapsedSeconds)
                / GestorJuego.TIEMPO_REFERENCIA_SEGUNDOS);
        bonusBar.setProgress(ratio);
        bonusBar.getStyleClass().remove("bonus-progress-low");
        if (ratio < 0.30) {
            bonusBar.getStyleClass().add("bonus-progress-low");
        }
    }

    private void refreshRegionVisuals() {
        for (Habitat habitat : Habitat.values()) {
            ColombiaMapData.RegionInfo info = ColombiaMapData.getRegion(habitat);
            Polygon poly = regionPolygons.get(habitat);
            Label pin = regionPins.get(habitat);

            pin.getStyleClass().remove("region-pin-selected");
            if (selectedHabitat == habitat) {
                poly.setFill(Color.web("#fbbf24", 0.42));
                poly.setStroke(Color.web("#fef08a", 0.98));
                pin.getStyleClass().add("region-pin-selected");
            } else {
                Color base = info.fillColor();
                poly.setFill(Color.color(base.getRed(), base.getGreen(), base.getBlue(), 0.08));
                poly.setStroke(Color.color(1.0, 1.0, 1.0, 0.25));
            }
        }
    }

    private void refreshThreatVisuals() {
        for (NivelAmenaza amenaza : NivelAmenaza.values()) {
            for (HBox card : new HBox[]{level4ThreatCards.get(amenaza), level5ThreatCards.get(amenaza)}) {
                if (card == null) continue;
                card.getStyleClass().remove("threat-card-selected");
                if (selectedAmenaza == amenaza) {
                    card.getStyleClass().add("threat-card-selected");
                }
            }
        }
    }

    private void updateSelectionSummary() {
        selectedHabitatLabel.setText("🗺️ Hábitat: " +
                (selectedHabitat == null ? "Sin elegir" : selectedHabitat.getNombreVisible()));
        selectedThreatLabel.setText("🛡️ Amenaza: " +
                (selectedAmenaza == null ? "Sin elegir" : selectedAmenaza.getNombreVisible()));
    }

    private void updateVerifyButtonState() {
        boolean ready;
        if (awaitingContinue) {
            ready = false;
        } else if (displayedLevel <= 3) {
            ready = (selectedHabitat != null);
        } else if (displayedLevel == 4) {
            ready = (selectedAmenaza != null);
        } else {
            ready = (selectedHabitat != null && selectedAmenaza != null);
        }
        verifyButton.setDisable(!ready);
    }

    private boolean isMapInteractive() {
        return displayedLevel != 4;
    }

    private boolean isThreatInteractive() {
        return displayedLevel >= 4;
    }

    private void animatePop(Node node) {
        ScaleTransition st = new ScaleTransition(Duration.millis(170), node);
        st.setFromX(1.0);
        st.setFromY(1.0);
        st.setToX(1.24);
        st.setToY(1.24);
        st.setAutoReverse(true);
        st.setCycleCount(2);
        st.play();
    }

    private void animateShake(Node node) {
        TranslateTransition tt = new TranslateTransition(Duration.millis(55), node);
        tt.setFromX(0);
        tt.setByX(8);
        tt.setCycleCount(6);
        tt.setAutoReverse(true);
        tt.setOnFinished(e -> node.setTranslateX(0));
        tt.play();
    }

    private void clearModalAnimations() {
        for (Animation a : modalAnimations) a.stop();
        modalAnimations.clear();
    }

    private void cleanup() {
        cancelErrorAutoHide();
        if (questionTimer != null) questionTimer.stop();
        if (currentAnimalAnim != null) currentAnimalAnim.stop();
        for (Animation a : cloudAnimations) a.stop();
        cloudAnimations.clear();
        clearPlacedAnimals();
        clearModalAnimations();
    }
}
