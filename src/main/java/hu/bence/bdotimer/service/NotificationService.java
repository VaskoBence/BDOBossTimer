package hu.bence.bdotimer.service;

import hu.bence.bdotimer.model.AppSettings;
import hu.bence.bdotimer.model.BossOccurrence;

import java.awt.*;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.awt.TrayIcon;

public class NotificationService {

    private static final List<Integer> ALERT_TIMES =
            List.of(60, 30, 15);

    private final AppSettings settings;
    private final SoundService soundService;
    private final TrayIcon trayIcon;

    private final Set<String> sentNotifications =
            new HashSet<>();


    public NotificationService(
            AppSettings settings,
            SoundService soundService,
            TrayIcon trayIcon
    ) {
        this.settings = settings;
        this.soundService = soundService;
        this.trayIcon = trayIcon;
    }



    public void checkNotifications(
            List<BossOccurrence> upcomingBosses
    ) {
        if (trayIcon == null) {
            return;
        }

        LocalDateTime now =
                LocalDateTime.now();

        List<String> messages =
                new ArrayList<>();

        for (BossOccurrence boss : upcomingBosses) {

            Duration remaining =
                    Duration.between(
                            now,
                            boss.spawnTime()
                    );

            long remainingSeconds =
                    remaining.getSeconds();

            if (remainingSeconds <= 0) {
                continue;
            }

            for (int alertMinutes : ALERT_TIMES) {

                if (!settings.isAlertEnabled(
                        alertMinutes
                )) {
                    continue;
                }

                if (!isNotificationDue(
                        remainingSeconds,
                        alertMinutes
                )) {
                    continue;
                }

                String notificationId =
                        createNotificationId(
                                boss,
                                alertMinutes
                        );

                if (!sentNotifications.add(
                        notificationId
                )) {
                    continue;
                }

                messages.add(
                        alertMinutes
                                + " minutes: "
                                + String.join(
                                " + ",
                                boss.bosses()
                        )
                );
            }
        }

        if (!messages.isEmpty()) {
            showNotification(messages);
            soundService.playNotificationSound();
        }
    }

    private boolean isNotificationDue(
            long remainingSeconds,
            int alertMinutes
    ) {
        long targetSeconds =
                alertMinutes * 60L;

        /*
         * Egy 60 másodperces ablakban engedjük
         * elküldeni az értesítést.
         *
         * Például a 30 perces értesítés:
         *
         * 29:00 - 30:00 között.
         */
        return remainingSeconds <= targetSeconds
                && remainingSeconds
                > targetSeconds - 60;
    }

    private String createNotificationId(
            BossOccurrence boss,
            int alertMinutes
    ) {
        return boss.spawnTime()
                + "|"
                + String.join(
                "+",
                boss.bosses()
        )
                + "|"
                + alertMinutes;
    }

    private void showNotification(
            List<String> messages
    ) {
        trayIcon.displayMessage(
                "BDO Boss Timer",
                String.join(
                        "\n",
                        messages
                ),
                TrayIcon.MessageType.INFO
        );
    }
}