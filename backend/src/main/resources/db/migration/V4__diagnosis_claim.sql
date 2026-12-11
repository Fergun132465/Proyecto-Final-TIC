-- El diagnóstico lo ejecuta n8n: una incidencia se "reclama" (PROCESANDO) antes de analizarla
-- para que dos ejecuciones no tomen la misma. Si n8n se cae, el reclamo vence y se vuelve a ofrecer.

ALTER TABLE incidents DROP CONSTRAINT IF EXISTS incidents_ai_state_check;
ALTER TABLE incidents ADD CONSTRAINT ck_incidents_ai_state
    CHECK (ai_state IN ('NO_CONFIGURADA', 'PENDIENTE', 'PROCESANDO', 'COMPLETADA', 'FALLIDA'));

ALTER TABLE incidents ADD COLUMN ai_claimed_at TIMESTAMPTZ;

DROP INDEX IF EXISTS idx_incidents_pending_ai;
CREATE INDEX idx_incidents_pending_ai ON incidents (id) WHERE ai_state IN ('PENDIENTE', 'PROCESANDO');
