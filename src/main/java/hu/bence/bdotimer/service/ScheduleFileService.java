package hu.bence.bdotimer.service;

import hu.bence.bdotimer.model.WeeklyBossSpawn;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class ScheduleFileService {

    private final Path schedulePath =
            Path.of(
                    System.getProperty("user.home"),
                    ".bdo-boss-timer",
                    "boss-schedule.csv"
            );

    public ScheduleFileService() {
        createScheduleFileIfMissing();
    }

    private void createScheduleFileIfMissing() {

        if (Files.exists(schedulePath)) {
            return;
        }

        try {
            Files.createDirectories(
                    schedulePath.getParent()
            );

            try (
                    InputStream inputStream =
                            getClass().getResourceAsStream(
                                    "/boss-schedule.csv"
                            )
            ) {

                if (inputStream == null) {
                    throw new IllegalStateException(
                            "Default boss-schedule.csv not found."
                    );
                }

                Files.copy(
                        inputStream,
                        schedulePath,
                        StandardCopyOption.REPLACE_EXISTING
                );
            }

        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Could not create schedule file.",
                    exception
            );
        }
    }

    public List<WeeklyBossSpawn> load() {

        List<WeeklyBossSpawn> schedule =
                new ArrayList<>();

        try {

            for (String line :
                    Files.readAllLines(schedulePath)) {

                String trimmed =
                        line.trim();

                if (trimmed.isEmpty()
                        || trimmed.startsWith("#")) {
                    continue;
                }

                String[] parts =
                        trimmed.split(",", 3);

                if (parts.length != 3) {
                    continue;
                }

                DayOfWeek day =
                        DayOfWeek.valueOf(
                                parts[0].trim()
                        );

                LocalTime time =
                        LocalTime.parse(
                                parts[1].trim()
                        );

                String boss =
                        parts[2].trim();

                schedule.add(
                        new WeeklyBossSpawn(
                                day,
                                time,
                                List.of(boss)
                        )
                );
            }

        } catch (Exception exception) {
            System.err.println(
                    "Could not load boss schedule."
            );

            exception.printStackTrace();
        }

        return schedule;
    }

    public void save(
            List<WeeklyBossSpawn> schedule
    ) {

        List<String> lines =
                new ArrayList<>();

        lines.add("# DAY,TIME,BOSS");

        for (WeeklyBossSpawn spawn : schedule) {

            for (String boss : spawn.bosses()) {

                lines.add(
                        spawn.day()
                                + ","
                                + spawn.time()
                                + ","
                                + boss
                );
            }
        }

        try {
            Files.write(
                    schedulePath,
                    lines
            );

        } catch (IOException exception) {

            System.err.println(
                    "Could not save boss schedule."
            );

            exception.printStackTrace();
        }
    }

    public Path getSchedulePath() {
        return schedulePath;
    }
}