package hu.bence.bdotimer.service;

import hu.bence.bdotimer.model.BossOccurrence;
import hu.bence.bdotimer.model.WeeklyBossSpawn;

import java.time.LocalDateTime;
import java.util.*;

public class ScheduleService {

    private List<WeeklyBossSpawn> schedule;


    public ScheduleService(
            List<WeeklyBossSpawn> schedule
    ) {
        this.schedule =
                new ArrayList<>(schedule);
    }

    public void setSchedule(
            List<WeeklyBossSpawn> schedule
    ) {
        this.schedule =
                new ArrayList<>(schedule);
    }


    public List<BossOccurrence> getUpcomingOccurrences() {
        LocalDateTime now = LocalDateTime.now();

        Map<LocalDateTime, LinkedHashSet<String>> groupedBosses =
                new TreeMap<>();

        for (WeeklyBossSpawn entry : schedule) {
            LocalDateTime spawnTime =
                    calculateNextOccurrence(entry, now);

            groupedBosses
                    .computeIfAbsent(
                            spawnTime,
                            ignored -> new LinkedHashSet<>()
                    )
                    .addAll(entry.bosses());
        }

        return groupedBosses.entrySet()
                .stream()
                .map(entry -> new BossOccurrence(
                        entry.getKey(),
                        List.copyOf(entry.getValue())
                ))
                .toList();
    }

    public List<WeeklyBossSpawn> getWeeklySchedule() {
        return schedule;
    }

    private LocalDateTime calculateNextOccurrence(
            WeeklyBossSpawn entry,
            LocalDateTime now
    ) {
        int currentDay =
                now.getDayOfWeek().getValue();

        int targetDay =
                entry.day().getValue();

        int daysUntil =
                (targetDay - currentDay + 7) % 7;

        LocalDateTime occurrence = LocalDateTime.of(
                now.toLocalDate().plusDays(daysUntil),
                entry.time()
        );

        if (!occurrence.isAfter(now)) {
            occurrence = occurrence.plusWeeks(1);
        }

        return occurrence;
    }
}