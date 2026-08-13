package hu.bence.bdotimer.service;

import hu.bence.bdotimer.model.AppSettings;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class SettingsService {

    private final Path settingsPath =
            Path.of(
                    System.getProperty("user.home"),
                    ".bdo-boss-timer",
                    "settings.properties"
            );

    public AppSettings load() {

        AppSettings settings =
                new AppSettings();

        if (!Files.exists(settingsPath)) {
            return settings;
        }

        Properties properties =
                new Properties();

        try (
                Reader reader =
                        Files.newBufferedReader(settingsPath)
        ) {
            properties.load(reader);

            settings.setAlert60Enabled(
                    Boolean.parseBoolean(
                            properties.getProperty(
                                    "alert60",
                                    "true"
                            )
                    )
            );

            settings.setAlert30Enabled(
                    Boolean.parseBoolean(
                            properties.getProperty(
                                    "alert30",
                                    "true"
                            )
                    )
            );

            settings.setAlert15Enabled(
                    Boolean.parseBoolean(
                            properties.getProperty(
                                    "alert15",
                                    "true"
                            )
                    )
            );

            settings.setSoundEnabled(
                    Boolean.parseBoolean(
                            properties.getProperty(
                                    "soundEnabled",
                                    "true"
                            )
                    )
            );

            settings.setSelectedSound(
                    properties.getProperty(
                            "selectedSound",
                            "Ding"
                    )
            );


            settings.setVolume(
                    Integer.parseInt(
                            properties.getProperty(
                                    "volume",
                                    "70"
                            )
                    )
            );

            settings.setAlwaysOnTop(
                    Boolean.parseBoolean(
                            properties.getProperty(
                                    "alwaysOnTop",
                                    "false"
                            )
                    )
            );

        } catch (Exception exception) {
            System.err.println(
                    "Could not load settings."
            );

            exception.printStackTrace();
        }

        return settings;
    }

    public void save(AppSettings settings) {

        Properties properties =
                new Properties();

        properties.setProperty(
                "alert60",
                String.valueOf(
                        settings.isAlert60Enabled()
                )
        );

        properties.setProperty(
                "alert30",
                String.valueOf(
                        settings.isAlert30Enabled()
                )
        );

        properties.setProperty(
                "alert15",
                String.valueOf(
                        settings.isAlert15Enabled()
                )
        );

        properties.setProperty(
                "soundEnabled",
                String.valueOf(
                        settings.isSoundEnabled()
                )
        );

        properties.setProperty(
                "selectedSound",
                settings.getSelectedSound()
        );

        properties.setProperty(
                "volume",
                String.valueOf(
                        settings.getVolume()
                )
        );

        properties.setProperty(
                "alwaysOnTop",
                String.valueOf(
                        settings.isAlwaysOnTop()
                )
        );

        try {

            Files.createDirectories(
                    settingsPath.getParent()
            );

            try (
                    Writer writer =
                            Files.newBufferedWriter(
                                    settingsPath
                            )
            ) {
                properties.store(
                        writer,
                        "BDO Boss Timer Settings"
                );
            }

        } catch (IOException exception) {

            System.err.println(
                    "Could not save settings."
            );

            exception.printStackTrace();
        }
    }
}