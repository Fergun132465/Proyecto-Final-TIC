package pe.informaticrepair.api.incident.domain;

public enum IncidentStatus {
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

    public String label() {
        return label;
    }
}
