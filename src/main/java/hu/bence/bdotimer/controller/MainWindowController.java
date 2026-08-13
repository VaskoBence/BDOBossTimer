package hu.bence.bdotimer.controller;

import hu.bence.bdotimer.model.AppSettings;
import hu.bence.bdotimer.model.BossOccurrence;
import hu.bence.bdotimer.service.*;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;

import java.io.IOException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;


public class MainWindowController {

    @FXML
    private Label bossNameLabel;

    @FXML
    private Label countdownLabel;

    @FXML
    private Label spawnTimeLabel;

    @FXML
    private VBox upcomingContainer;


    private Stage stage;

    private ScheduleService scheduleService;
    private ScheduleFileService scheduleFileService;

    private AppSettings settings;
    private SettingsService settingsService;

    private SoundService soundService;
    private NotificationService notificationService;

    private Timeline countdownTimeline;


    private double dragOffsetX;
    private double dragOffsetY;


    private final DateTimeFormatter spawnTimeFormatter =
            DateTimeFormatter.ofPattern(
                    "EEEE, HH:mm"
            );


    public void initializeServices(
            Stage stage,
            ScheduleService scheduleService,
            ScheduleFileService scheduleFileService,
            AppSettings settings,
            SettingsService settingsService,
            SoundService soundService,
            NotificationService notificationService
    ) {

        this.stage = stage;

        this.scheduleService =
                scheduleService;

        this.scheduleFileService =
                scheduleFileService;

        this.settings =
                settings;

        this.settingsService =
                settingsService;

        this.soundService =
                soundService;

        this.notificationService =
                notificationService;


        updateDisplay();
        startCountdown();
    }


    private void startCountdown() {

        countdownTimeline =
                new Timeline(
                        new KeyFrame(
                                Duration.seconds(1),
                                event -> updateDisplay()
                        )
                );

        countdownTimeline.setCycleCount(
                Timeline.INDEFINITE
        );

        countdownTimeline.play();
    }


    private void updateDisplay() {

        List<BossOccurrence> upcomingBosses =
                scheduleService
                        .getUpcomingOccurrences();


        notificationService.checkNotifications(
                upcomingBosses
        );


        if (upcomingBosses.isEmpty()) {

            bossNameLabel.setText(
                    "No bosses"
            );

            countdownLabel.setText(
                    "--:--:--"
            );

            spawnTimeLabel.setText("");

            upcomingContainer
                    .getChildren()
                    .clear();

            return;
        }


        BossOccurrence nextBoss =
                upcomingBosses.getFirst();


        bossNameLabel.setText(
                String.join(
                        " + ",
                        nextBoss.bosses()
                )
        );


        spawnTimeLabel.setText(
                nextBoss.spawnTime()
                        .format(
                                spawnTimeFormatter
                        )
        );


        java.time.Duration remaining =
                java.time.Duration.between(
                        LocalDateTime.now(),
                        nextBoss.spawnTime()
                );


        countdownLabel.setText(
                formatDuration(
                        remaining
                )
        );


        updateUpcoming(
                upcomingBosses
        );
    }


    private void updateUpcoming(
            List<BossOccurrence> upcomingBosses
    ) {

        upcomingContainer
                .getChildren()
                .clear();


        upcomingBosses.stream()
                .skip(1)
                .limit(3)
                .forEach(
                        this::addUpcomingBoss
                );
    }


    private void addUpcomingBoss(
            BossOccurrence boss
    ) {

        java.time.Duration remaining =
                java.time.Duration.between(
                        LocalDateTime.now(),
                        boss.spawnTime()
                );


        VBox bossBox =
                new VBox(2);

        bossBox
                .getStyleClass()
                .add(
                        "upcoming-boss"
                );


        Label nameLabel =
                new Label(
                        String.join(
                                " + ",
                                boss.bosses()
                        )
                );

        nameLabel
                .getStyleClass()
                .add(
                        "upcoming-boss-name"
                );


        Label timeLabel =
                new Label(
                        boss.spawnTime()
                                .format(
                                        spawnTimeFormatter
                                )
                                + "  •  "
                                + formatDuration(
                                remaining
                        )
                );

        timeLabel
                .getStyleClass()
                .add(
                        "upcoming-boss-time"
                );


        bossBox.getChildren()
                .addAll(
                        nameLabel,
                        timeLabel
                );


        upcomingContainer
                .getChildren()
                .add(
                        bossBox
                );
    }


    private String formatDuration(
            java.time.Duration duration
    ) {

        long totalSeconds =
                Math.max(
                        0,
                        duration.getSeconds()
                );


        long days =
                totalSeconds / 86_400;

        long hours =
                (totalSeconds % 86_400)
                        / 3_600;

        long minutes =
                (totalSeconds % 3_600)
                        / 60;

        long seconds =
                totalSeconds % 60;


        if (days > 0) {

            return String.format(
                    "%dd %02d:%02d:%02d",
                    days,
                    hours,
                    minutes,
                    seconds
            );
        }


        return String.format(
                "%02d:%02d:%02d",
                hours,
                minutes,
                seconds
        );
    }


    // =========================
    // WINDOW CONTROLS
    // =========================

    @FXML
    private void hideWindow() {
        stage.hide();
    }


    @FXML
    private void startDrag(
            javafx.scene.input.MouseEvent event
    ) {

        dragOffsetX =
                event.getSceneX();

        dragOffsetY =
                event.getSceneY();
    }


    @FXML
    private void dragWindow(
            javafx.scene.input.MouseEvent event
    ) {

        stage.setX(
                event.getScreenX()
                        - dragOffsetX
        );

        stage.setY(
                event.getScreenY()
                        - dragOffsetY
        );
    }


    // Ezeket a következő körben
    // kötjük rá a JavaFX dialogokra.

    @FXML
    private void openSettings() {

        try {

            FXMLLoader loader =
                    new FXMLLoader(
                            getClass()
                                    .getResource(
                                            "/fxml/settings.fxml"
                                    )
                    );

            Parent root =
                    loader.load();


            SettingsController controller =
                    loader.getController();

            controller.initializeServices(
                    stage,
                    settings,
                    settingsService,
                    soundService
            );


            Scene scene =
                    new Scene(root);

            scene.getStylesheets().add(
                    getClass()
                            .getResource(
                                    "/css/style.css"
                            )
                            .toExternalForm()
            );


            Stage dialog =
                    new Stage();

            dialog.initStyle(
                    StageStyle.UNDECORATED
            );

            dialog.initOwner(stage);

            dialog.initModality(
                    Modality.WINDOW_MODAL
            );

            dialog.setScene(scene);

            dialog.setResizable(false);

            dialog.showAndWait();


        } catch (IOException exception) {

            System.err.println(
                    "Could not open settings."
            );

            exception.printStackTrace();
        }
    }


    @FXML
    private void openScheduleEditor() {

        try {

            FXMLLoader loader =
                    new FXMLLoader(
                            getClass()
                                    .getResource(
                                            "/fxml/schedule-editor.fxml"
                                    )
                    );

            Parent root =
                    loader.load();


            ScheduleEditorController controller =
                    loader.getController();

            controller.initializeServices(
                    scheduleFileService,
                    scheduleService
            );


            Scene scene =
                    new Scene(root);

            scene.getStylesheets().add(
                    getClass()
                            .getResource(
                                    "/css/style.css"
                            )
                            .toExternalForm()
            );


            Stage dialog =
                    new Stage();

            dialog.initStyle(
                    StageStyle.UNDECORATED
            );

            dialog.initOwner(stage);

            dialog.initModality(
                    Modality.WINDOW_MODAL
            );

            dialog.setScene(scene);

            dialog.setResizable(false);

            dialog.showAndWait();


            // Rögtön frissüljön a főablak.
            updateDisplay();


        } catch (IOException exception) {

            System.err.println(
                    "Could not open schedule editor."
            );

            exception.printStackTrace();
        }
    }
}