package hu.bence.bdotimer.model;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

/**
 * Egy boss vagy bosscsoport heti, ismétlődő időpontja.
 */
public record WeeklyBossSpawn(
        DayOfWeek day,
        LocalTime time,
        List<String> bosses
) {
}