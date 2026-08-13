package hu.bence.bdotimer.controller;

import hu.bence.bdotimer.model.WeeklyBossSpawn;
import hu.bence.bdotimer.service.ScheduleFileService;
import hu.bence.bdotimer.service.ScheduleService;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;


public class ScheduleEditorController {

    @FXML
    private TableView<WeeklyBossSpawn> scheduleTable;

    @FXML
    private TableColumn<WeeklyBossSpawn, String> bossColumn;

    @FXML
    private TableColumn<WeeklyBossSpawn, String> dayColumn;

    @FXML
    private TableColumn<WeeklyBossSpawn, String> timeColumn;


    @FXML
    private TextField bossNameField;

    @FXML
    private ComboBox<DayOfWeek> dayComboBox;

    @FXML
    private TextField timeField;


    private ScheduleFileService scheduleFileService;
    private ScheduleService scheduleService;


    private final ObservableList<WeeklyBossSpawn> schedule =
            FXCollections.observableArrayList();


    private static final DateTimeFormatter TIME_FORMATTER =
            DateTimeFormatter.ofPattern(
                    "HH:mm"
            );

    private static final DateTimeFormatter TIME_PARSER =
            DateTimeFormatter.ofPattern(
                    "H:mm"
            );

    private double dragOffsetX;
    private double dragOffsetY;


    @FXML
    private void initialize() {

        scheduleTable.setItems(
                schedule
        );


        bossColumn.setCellValueFactory(
                cell ->
                        new ReadOnlyStringWrapper(
                                String.join(
                                        " + ",
                                        cell.getValue()
                                                .bosses()
                                )
                        )
        );


        dayColumn.setCellValueFactory(
                cell ->
                        new ReadOnlyStringWrapper(
                                cell.getValue()
                                        .day()
                                        .getDisplayName(
                                                TextStyle.FULL,
                                                Locale.ENGLISH
                                        )
                        )
        );


        timeColumn.setCellValueFactory(
                cell ->
                        new ReadOnlyStringWrapper(
                                cell.getValue()
                                        .time()
                                        .format(
                                                TIME_FORMATTER
                                        )
                        )
        );


        dayComboBox
                .getItems()
                .setAll(
                        DayOfWeek.values()
                );

        dayComboBox.setValue(
                DayOfWeek.MONDAY
        );


        scheduleTable
                .getSelectionModel()
                .selectedItemProperty()
                .addListener(
                        (
                                observable,
                                oldValue,
                                selected
                        ) -> {

                            if (selected != null) {
                                loadSelectedBoss(
                                        selected
                                );
                            }
                        }
                );
    }


    public void initializeServices(
            ScheduleFileService scheduleFileService,
            ScheduleService scheduleService
    ) {
        this.scheduleFileService =
                scheduleFileService;

        this.scheduleService =
                scheduleService;


        schedule.setAll(
                scheduleFileService.load()
        );
    }


    private void loadSelectedBoss(
            WeeklyBossSpawn spawn
    ) {

        bossNameField.setText(
                spawn.bosses().getFirst()
        );

        dayComboBox.setValue(
                spawn.day()
        );

        timeField.setText(
                spawn.time()
                        .format(
                                TIME_FORMATTER
                        )
        );
    }


    @FXML
    private void addBoss() {

        WeeklyBossSpawn spawn =
                readForm();

        if (spawn == null) {
            return;
        }

        schedule.add(
                spawn
        );

        saveAndRefresh();

        clearForm();
    }


    @FXML
    private void editSelectedBoss() {

        int selectedIndex =
                scheduleTable
                        .getSelectionModel()
                        .getSelectedIndex();

        if (selectedIndex < 0) {

            showWarning(
                    "Select a boss first."
            );

            return;
        }


        WeeklyBossSpawn spawn =
                readForm();

        if (spawn == null) {
            return;
        }


        schedule.set(
                selectedIndex,
                spawn
        );

        saveAndRefresh();

        clearForm();
    }


    @FXML
    private void removeSelectedBoss() {

        int selectedIndex =
                scheduleTable
                        .getSelectionModel()
                        .getSelectedIndex();

        if (selectedIndex < 0) {

            showWarning(
                    "Select a boss first."
            );

            return;
        }


        schedule.remove(
                selectedIndex
        );

        saveAndRefresh();

        clearForm();
    }


    private WeeklyBossSpawn readForm() {

        String bossName =
                bossNameField
                        .getText()
                        .trim();


        if (bossName.isEmpty()) {

            showWarning(
                    "Boss name is required."
            );

            return null;
        }


        DayOfWeek day =
                dayComboBox.getValue();

        if (day == null) {

            showWarning(
                    "Select a day."
            );

            return null;
        }


        try {

            LocalTime time =
                    LocalTime.parse(
                            timeField
                                    .getText()
                                    .trim(),
                            TIME_PARSER
                    );


            return new WeeklyBossSpawn(
                    day,
                    time,
                    List.of(
                            bossName
                    )
            );


        } catch (
                DateTimeParseException exception
        ) {

            showWarning(
                    "Use HH:mm format."
            );

            return null;
        }
    }


    private void saveAndRefresh() {

        List<WeeklyBossSpawn> updated =
                new ArrayList<>(
                        schedule
                );


        scheduleFileService.save(
                updated
        );

        scheduleService.setSchedule(
                updated
        );


        scheduleTable.refresh();
    }


    private void clearForm() {

        bossNameField.clear();

        dayComboBox.setValue(
                DayOfWeek.MONDAY
        );

        timeField.setText(
                "20:00"
        );

        scheduleTable
                .getSelectionModel()
                .clearSelection();
    }


    private void showWarning(
            String message
    ) {

        Alert alert =
                new Alert(
                        Alert.AlertType.WARNING
                );

        alert.setTitle(
                "BDO Boss Timer"
        );

        alert.setHeaderText(null);

        alert.setContentText(
                message
        );

        alert.showAndWait();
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


    @FXML
    private void close(
            ActionEvent event
    ) {

        ((Node) event.getSource())
                .getScene()
                .getWindow()
                .hide();
    }
}