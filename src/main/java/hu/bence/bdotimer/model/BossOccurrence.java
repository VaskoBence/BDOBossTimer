package hu.bence.bdotimer.model;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Egy boss következő konkrét előfordulása.
 */
public record BossOccurrence(
        LocalDateTime spawnTime,
        List<String> bosses
) {
}