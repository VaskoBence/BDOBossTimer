package hu.bence.bdotimer.service;

import javafx.application.Platform;
import javafx.stage.Stage;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;

public class TrayService {

    private final Stage mainWindow;
    private TrayIcon trayIcon;

    public TrayService(Stage mainWindow) throws IOException {
        this.mainWindow = mainWindow;

        initializeTray();
    }

    private void initializeTray() throws IOException {

        if (!SystemTray.isSupported()) {
            System.err.println(
                    "System tray is not supported."
            );
            return;
        }

        BufferedImage image =
                ImageIO.read(
                        getClass()
                                .getResourceAsStream(
                                        "/icon/bdo-icon.png"
                                )
                );

        Graphics2D graphics =
                image.createGraphics();

        graphics.setColor(Color.WHITE);

        graphics.fillOval(
                2,
                2,
                12,
                12
        );

        graphics.dispose();


        PopupMenu menu =
                new PopupMenu();

        MenuItem openItem =
                new MenuItem("Open");

        MenuItem exitItem =
                new MenuItem("Exit");


        openItem.addActionListener(
                event -> showWindow()
        );

        exitItem.addActionListener(
                event -> exitApplication()
        );


        menu.add(openItem);
        menu.addSeparator();
        menu.add(exitItem);


        trayIcon =
                new TrayIcon(
                        image,
                        "BDO Boss Timer",
                        menu
                );

        trayIcon.setImageAutoSize(true);


        // Tray icon click
        trayIcon.addActionListener(
                event -> showWindow()
        );


        try {
            SystemTray
                    .getSystemTray()
                    .add(trayIcon);

        } catch (AWTException exception) {

            System.err.println(
                    "Could not add tray icon."
            );

            trayIcon = null;
        }
    }


    private void showWindow() {

        Platform.runLater(() -> {

            mainWindow.show();

            mainWindow.setIconified(false);

            mainWindow.toFront();

            mainWindow.requestFocus();
        });
    }


    private void exitApplication() {

        if (trayIcon != null) {

            SystemTray
                    .getSystemTray()
                    .remove(trayIcon);
        }

        Platform.runLater(() -> {

            mainWindow.close();

            Platform.exit();

            System.exit(0);
        });
    }


    public TrayIcon getTrayIcon() {
        return trayIcon;
    }
}