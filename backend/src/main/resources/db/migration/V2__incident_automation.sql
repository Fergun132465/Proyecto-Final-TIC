ALTER TABLE incidents
    ADD COLUMN telegram_update_id BIGINT UNIQUE,
    ADD COLUMN ai_state VARCHAR(20) NOT NULL DEFAULT 'NO_CONFIGURADA'
        CHECK (ai_state IN ('NO_CONFIGURADA', 'PENDIENTE', 'COMPLETADA', 'FALLIDA')),
    ADD COLUMN ai_processing_ms BIGINT;

UPDATE incidents SET ai_state = 'COMPLETADA'
WHERE ai_possible_causes IS NOT NULL OR ai_recommendations IS NOT NULL;

CREATE INDEX idx_incidents_pending_ai ON incidents (id) WHERE ai_state = 'PENDIENTE';

CREATE TABLE telegram_notifications (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    incident_id BIGINT NOT NULL REFERENCES incidents (id),
    chat_id BIGINT NOT NULL,
    message TEXT NOT NULL,
    attempts INTEGER NOT NULL DEFAULT 0,
    next_attempt_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    sent_at TIMESTAMPTZ,
    failed_at TIMESTAMPTZ
);

CREATE INDEX idx_telegram_notifications_due ON telegram_notifications (next_attempt_at, id)
    WHERE sent_at IS NULL AND failed_at IS NULL;
