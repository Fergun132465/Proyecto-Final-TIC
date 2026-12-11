package pe.informaticrepair.api.incident.event;

/** Aviso interno de que una incidencia cambió. Alimenta el stream SSE del panel. */
public record IncidentChangedEvent(Type type, String trackingCode) {

    public enum Type {
        /** Se registró una incidencia nueva. */
        CREATED,
        /** Cambió su estado o se agregó una observación. */
        UPDATED,
        /** Terminó el diagnóstico con IA (completado o fallido). */
        DIAGNOSED
    }
}
