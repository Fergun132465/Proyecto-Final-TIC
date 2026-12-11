-- Configuración organizacional: datos del negocio que el bot de Telegram usa para responder
-- (horarios, precios referenciales, canales de atención, políticas, etc.).

CREATE TABLE organization_settings (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    title VARCHAR(120) NOT NULL,
    content TEXT NOT NULL,
    sort_order INTEGER NOT NULL DEFAULT 0,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_organization_settings_title_nonempty CHECK (length(btrim(title)) > 0),
    CONSTRAINT ck_organization_settings_content_nonempty CHECK (length(btrim(content)) > 0),
    CONSTRAINT ck_organization_settings_sort_order CHECK (sort_order >= 0)
);

CREATE UNIQUE INDEX uq_organization_settings_title_ci ON organization_settings (lower(title));
CREATE INDEX idx_organization_settings_active_order ON organization_settings (sort_order, id) WHERE active;
