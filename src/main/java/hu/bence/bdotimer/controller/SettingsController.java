package hu.bence.bdotimer.controller;

import hu.bence.bdotimer.model.AppSettings;
import hu.bence.bdotimer.service.SettingsService;
import hu.bence.bdotimer.service.SoundService;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

public class SettingsController {

    @FXML
    private CheckBox alert60CheckBox;

    @FXML
    private CheckBox alert30CheckBox;

    @FXML
    private CheckBox alert15CheckBox;

    @FXML
    private CheckBox soundEnabledCheckBox;

    @FXML
    private ComboBox<String> soundComboBox;

    @FXML
    private Slider volumeSlider;

    @FXML
    private CheckBox alwaysOnTopCheckBox;

    @FXML
    private Button testSoundButton;


    private Stage mainStage;

    private AppSettings settings;
    private SettingsService settingsService;
    private SoundService soundService;

    private double dragOffsetX;
    private double dragOffsetY;

    @FXML
    private void initialize() {

        soundComboBox
                .getItems()
                .setAll(
                        "BDO Boss",
                        "BDO Cheer",
                        "BDO Enhance",
                        "Chord",
                        "Ding"
                );
    }


    public void initializeServices(
            Stage mainStage,
            AppSettings settings,
            SettingsService settingsService,
            SoundService soundService
    ) {
        this.mainStage =
                mainStage;

        this.settings =
                settings;

        this.settingsService =
                settingsService;

        this.soundService =
                soundService;


        alert60CheckBox.setSelected(
                settings.isAlert60Enabled()
        );

        alert30CheckBox.setSelected(
                settings.isAlert30Enabled()
        );

        alert15CheckBox.setSelected(
                settings.isAlert15Enabled()
        );

        soundEnabledCheckBox.setSelected(
                settings.isSoundEnabled()
        );


        String selectedSound =
                settings.getSelectedSound();

        if (!soundComboBox
                .getItems()
                .contains(selectedSound)) {

            selectedSound =
                    "Ding";
        }

        soundComboBox.setValue(
                selectedSound
        );


        volumeSlider.setValue(
                settings.getVolume()
        );

        alwaysOnTopCheckBox.setSelected(
                settings.isAlwaysOnTop()
        );


        updateSoundControls();
    }


    @FXML
    private void updateSoundControls() {

        boolean enabled =
                soundEnabledCheckBox
                        .isSelected();

        soundComboBox.setDisable(
                !enabled
        );

        volumeSlider.setDisable(
                !enabled
        );

        testSoundButton.setDisable(
                !enabled
        );
    }


    @FXML
    private void testSound() {

        soundService.playSound(
                soundComboBox.getValue(),
                (int) Math.round(
                        volumeSlider.getValue()
                )
        );
    }


    @FXML
    private void save(
            ActionEvent event
    ) {

        settings.setAlert60Enabled(
                alert60CheckBox.isSelected()
        );

        settings.setAlert30Enabled(
                alert30CheckBox.isSelected()
        );

        settings.setAlert15Enabled(
                alert15CheckBox.isSelected()
        );

        settings.setSoundEnabled(
                soundEnabledCheckBox.isSelected()
        );

        settings.setSelectedSound(
                soundComboBox.getValue()
        );

        settings.setVolume(
                (int) Math.round(
                        volumeSlider.getValue()
                )
        );

        settings.setAlwaysOnTop(
                alwaysOnTopCheckBox.isSelected()
        );


        settingsService.save(
                settings
        );


        mainStage.setAlwaysOnTop(
                settings.isAlwaysOnTop()
        );


        closeWindow(event);
    }


    @FXML
    private void cancel(
            ActionEvent event
    ) {
        closeWindow(event);
    }


    private void closeWindow(
            ActionEvent event
    ) {

        Stage stage =
                (Stage)
                        ((Node) event.getSource())
                                .getScene()
                                .getWindow();

        stage.close();
    }

    @FXML
    private void startDrag(MouseEvent event) {

        dragOffsetX = event.getSceneX();
        dragOffsetY = event.getSceneY();
    }


    @FXML
    private void dragWindow(MouseEvent event) {

        Stage stage =
                (Stage) ((Node) event.getSource())
                        .getScene()
                        .getWindow();

        stage.setX(
                event.getScreenX() - dragOffsetX
        );

        stage.setY(
                event.getScreenY() - dragOffsetY
        );
    }

}