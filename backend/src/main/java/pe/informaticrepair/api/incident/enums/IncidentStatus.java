package pe.informaticrepair.api.incident.enums;

public enum IncidentStatus {
    REGISTRADA("Registrada, falta entregar el equipo"),
    RECIBIDA("Recibida"),
    PENDIENTE_EVALUACION_TECNICA("Pendiente de evaluación técnica"),
    EN_DIAGNOSTICO("En diagnóstico"),
    EN_REPARACION("En reparación"),
    LISTA_PARA_ENTREGA("Lista para entrega"),
    ENTREGADA("Entregada"),
    CANCELADA("Cancelada");

    private final String label;

    IncidentStatus(String label) {
        this.label = label;
    }

    /** Indica que el equipo ya está solucionado o la solicitud terminó. */
    public boolean isResolved() {
        return this == LISTA_PARA_ENTREGA || this == ENTREGADA;
    }

    public String label() {
        return label;
    }
}
