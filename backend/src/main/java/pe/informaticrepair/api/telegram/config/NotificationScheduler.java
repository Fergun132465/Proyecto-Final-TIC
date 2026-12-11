package pe.informaticrepair.api.telegram.config;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import pe.informaticrepair.api.telegram.service.TelegramNotificationService;

@Component
public class NotificationScheduler {
    private final TelegramNotificationService notifications;

    public NotificationScheduler(TelegramNotificationService notifications) {
        this.notifications = notifications;
    }

    @Scheduled(fixedDelayString = "${app.notifications.poll-ms:2000}")
    public void sendPending() {
        notifications.sendNextPending();
    }
}
