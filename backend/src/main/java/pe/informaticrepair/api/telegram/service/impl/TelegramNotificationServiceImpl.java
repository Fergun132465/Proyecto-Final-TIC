package pe.informaticrepair.api.telegram.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.informaticrepair.api.client.telegram.TelegramClient;
import pe.informaticrepair.api.telegram.config.NotificationProperties;
import pe.informaticrepair.api.telegram.entity.TelegramNotification;
import pe.informaticrepair.api.telegram.repository.TelegramNotificationRepository;
import pe.informaticrepair.api.telegram.service.TelegramNotificationService;

@Service
public class TelegramNotificationServiceImpl implements TelegramNotificationService {
    private static final Logger LOGGER = LoggerFactory.getLogger(TelegramNotificationServiceImpl.class);
    private final TelegramNotificationRepository notifications;
    private final TelegramClient telegram;
    private final NotificationProperties properties;

    public TelegramNotificationServiceImpl(TelegramNotificationRepository notifications, TelegramClient telegram,
                                          NotificationProperties properties) {
        this.notifications = notifications;
        this.telegram = telegram;
        this.properties = properties;
    }

    @Override
    @Transactional
    public void enqueue(long incidentId, long chatId, String message) {
        notifications.save(new TelegramNotification(incidentId, chatId, message));
    }

    @Override
    @Transactional
    public void sendNextPending() {
        if (!telegram.configured()) {
            return;
        }
        notifications.findNextDue().ifPresent(notification -> {
            var result = telegram.send(notification.getChatId(), notification.getMessage());
            if (result.delivered()) {
                notification.markSent();
                return;
            }
            notification.registerFailure(result.status(), properties.maxAttempts(), properties.retryBaseDelay());
            if (notification.isFailed()) {
                LOGGER.warn("Se agotó el envío de la notificación {} (HTTP {})", notification.getId(),
                        result.status());
            }
        });
    }
}
