-- Estado inicial: la solicitud llegó por Telegram pero el equipo aún no se entregó al personal.
ALTER TABLE incidents DROP CONSTRAINT ck_incidents_status;
ALTER TABLE incidents ADD CONSTRAINT ck_incidents_status CHECK (
    status IN ('REGISTRADA', 'RECIBIDA', 'PENDIENTE_EVALUACION_TECNICA', 'EN_DIAGNOSTICO', 'EN_REPARACION',
               'LISTA_PARA_ENTREGA', 'ENTREGADA', 'CANCELADA'));
ALTER TABLE incidents ALTER COLUMN status SET DEFAULT 'REGISTRADA';

ALTER TABLE incident_history DROP CONSTRAINT ck_incident_history_previous_status;
ALTER TABLE incident_history ADD CONSTRAINT ck_incident_history_previous_status CHECK (
    previous_status IS NULL OR previous_status IN ('REGISTRADA', 'RECIBIDA', 'PENDIENTE_EVALUACION_TECNICA',
        'EN_DIAGNOSTICO', 'EN_REPARACION', 'LISTA_PARA_ENTREGA', 'ENTREGADA', 'CANCELADA'));
ALTER TABLE incident_history DROP CONSTRAINT ck_incident_history_new_status;
ALTER TABLE incident_history ADD CONSTRAINT ck_incident_history_new_status CHECK (
    new_status IN ('REGISTRADA', 'RECIBIDA', 'PENDIENTE_EVALUACION_TECNICA', 'EN_DIAGNOSTICO', 'EN_REPARACION',
                   'LISTA_PARA_ENTREGA', 'ENTREGADA', 'CANCELADA'));
