package pe.informaticrepair.api.telegram.service;

public interface TelegramNotificationService {

    /** Deja un aviso en cola para el cliente; un proceso programado lo envía. */
    void enqueue(long incidentId, long chatId, String message);

    /** Envía la siguiente notificación vencida, si el bot está configurado. */
    void sendNextPending();
}
