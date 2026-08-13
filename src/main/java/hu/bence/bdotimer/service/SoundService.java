package hu.bence.bdotimer.service;

import hu.bence.bdotimer.model.AppSettings;

import javafx.scene.media.AudioClip;

import java.net.URL;

public class SoundService {

    private final AppSettings settings;


    public SoundService(AppSettings settings) {
        this.settings = settings;
    }


    public void playNotificationSound() {

        if (!settings.isSoundEnabled()) {
            return;
        }

        playSound(
                settings.getSelectedSound(),
                settings.getVolume()
        );
    }


    public void playSound(
            String soundName,
            int volume
    ) {

        String soundPath =
                getSoundPath(soundName);


        URL resource =
                getClass().getResource(
                        soundPath
                );


        if (resource == null) {

            System.err.println(
                    "Sound file not found: "
                            + soundPath
            );

            return;
        }


        try {

            AudioClip audioClip =
                    new AudioClip(
                            resource.toExternalForm()
                    );


            double normalizedVolume =
                    Math.max(
                            0,
                            Math.min(
                                    100,
                                    volume
                            )
                    ) / 100.0;


            audioClip.setVolume(
                    normalizedVolume
            );

            audioClip.play();


        } catch (Exception exception) {

            System.err.println(
                    "Could not play sound: "
                            + soundName
            );

            exception.printStackTrace();
        }
    }


    private String getSoundPath(
            String soundName
    ) {

        return switch (soundName) {

            case "BDO Boss" ->
                    "/sounds/bdo-boss.mp3";

            case "BDO Cheer" ->
                    "/sounds/bdo-cheer.mp3";

            case "BDO Enhance" ->
                    "/sounds/bdo-enhance.mp3";

            case "Chord" ->
                    "/sounds/chord.wav";

            case "Ding" ->
                    "/sounds/ding.wav";

            default ->
                    "/sounds/ding.wav";
        };
    }
}