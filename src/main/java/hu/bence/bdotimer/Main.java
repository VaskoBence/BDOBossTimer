package hu.bence.bdotimer;

import hu.bence.bdotimer.controller.MainWindowController;
import hu.bence.bdotimer.model.AppSettings;
import hu.bence.bdotimer.service.*;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.IOException;

public class Main extends Application {

    private TrayService trayService;

    @Override
    public void start(Stage stage) throws IOException {

        Platform.setImplicitExit(false);


        // =========================
        // SERVICES
        // =========================

        SettingsService settingsService =
                new SettingsService();

        AppSettings settings =
                settingsService.load();


        ScheduleFileService scheduleFileService =
                new ScheduleFileService();

        ScheduleService scheduleService =
                new ScheduleService(
                        scheduleFileService.load()
                );


        SoundService soundService =
                new SoundService(settings);


        // =========================
        // FXML
        // =========================

        FXMLLoader loader =
                new FXMLLoader(
                        Main.class.getResource(
                                "/fxml/main-window.fxml"
                        )
                );

        Scene scene =
                new Scene(
                        loader.load()
                );

        scene.getStylesheets().add(
                Main.class.getResource(
                        "/css/style.css"
                ).toExternalForm()
        );

        scene.setFill(
                Color.TRANSPARENT
        );

        // =========================
        // WINDOW
        // =========================

        stage.initStyle(
                StageStyle.TRANSPARENT
        );

        stage.setScene(scene);
        stage.setResizable(false);

        stage.setAlwaysOnTop(
                settings.isAlwaysOnTop()
        );


        // =========================
        // TRAY
        // =========================

        trayService =
                new TrayService(stage);


        // =========================
        // NOTIFICATIONS
        // =========================

        NotificationService notificationService =
                new NotificationService(
                        settings,
                        soundService,
                        trayService.getTrayIcon()
                );


        // =========================
        // CONTROLLER
        // =========================

        MainWindowController controller =
                loader.getController();

        controller.initializeServices(
                stage,
                scheduleService,
                scheduleFileService,
                settings,
                settingsService,
                soundService,
                notificationService
        );

        stage.getIcons().add(
                new Image(
                        Main.class.getResourceAsStream(
                                "/icon/bdo-icon.png"
                        )
                )
        );


        stage.show();

        Rectangle2D bounds =
                Screen.getPrimary().getVisualBounds();

        stage.setX(
                bounds.getMaxX()
                        - stage.getWidth()
                        - 15
        );

        stage.setY(
                bounds.getMaxY()
                        - stage.getHeight()
                        - 15
        );
    }


    public static void main(String[] args) {
        launch(args);
    }
}