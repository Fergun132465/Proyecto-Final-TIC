-- Esquema inicial de InformaticRepair.

CREATE TABLE customers (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    full_name VARCHAR(200) NOT NULL,
    telegram_chat_id BIGINT NOT NULL,
    phone VARCHAR(32) NOT NULL,
    CONSTRAINT uq_customers_telegram_chat_id UNIQUE (telegram_chat_id),
    CONSTRAINT ck_customers_full_name_nonempty CHECK (length(btrim(full_name)) > 0),
    CONSTRAINT ck_customers_phone_nonempty CHECK (length(btrim(phone)) > 0)
);

CREATE TABLE users (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    full_name VARCHAR(200) NOT NULL,
    email VARCHAR(254) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    CONSTRAINT ck_users_full_name_nonempty CHECK (length(btrim(full_name)) > 0),
    CONSTRAINT ck_users_email_nonempty CHECK (length(btrim(email)) > 0),
    CONSTRAINT ck_users_password_hash_nonempty CHECK (length(btrim(password_hash)) > 0)
);

CREATE UNIQUE INDEX uq_users_email_case_insensitive ON users (lower(email));

CREATE TABLE incidents (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    tracking_code VARCHAR(32) NOT NULL,
    device_type VARCHAR(80) NOT NULL,
    device_brand VARCHAR(120),
    device_model VARCHAR(120),
    description TEXT NOT NULL,
    category VARCHAR(120),
    priority VARCHAR(20),
    status VARCHAR(40) NOT NULL DEFAULT 'RECIBIDA',
    ai_possible_causes JSONB,
    ai_recommendations JSONB,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_incidents_customer FOREIGN KEY (customer_id)
        REFERENCES customers (id),
    CONSTRAINT uq_incidents_tracking_code UNIQUE (tracking_code),
    CONSTRAINT ck_incidents_tracking_code_nonempty CHECK (length(btrim(tracking_code)) > 0),
    CONSTRAINT ck_incidents_device_type_nonempty CHECK (length(btrim(device_type)) > 0),
    CONSTRAINT ck_incidents_description_nonempty CHECK (length(btrim(description)) > 0),
    CONSTRAINT ck_incidents_category_nonempty CHECK (category IS NULL OR length(btrim(category)) > 0),
    CONSTRAINT ck_incidents_priority CHECK (
        priority IS NULL OR priority IN ('BAJA', 'MEDIA', 'ALTA', 'URGENTE')
    ),
    CONSTRAINT ck_incidents_status CHECK (
        status IN (
            'RECIBIDA',
            'PENDIENTE_EVALUACION_TECNICA',
            'EN_DIAGNOSTICO',
            'EN_REPARACION',
            'LISTA_PARA_ENTREGA',
            'ENTREGADA',
            'CANCELADA'
        )
    ),
    CONSTRAINT ck_incidents_ai_possible_causes_array CHECK (
        ai_possible_causes IS NULL OR jsonb_typeof(ai_possible_causes) = 'array'
    ),
    CONSTRAINT ck_incidents_ai_recommendations_array CHECK (
        ai_recommendations IS NULL OR jsonb_typeof(ai_recommendations) = 'array'
    )
);

CREATE INDEX idx_incidents_customer_id ON incidents (customer_id);
CREATE INDEX idx_incidents_status_created_at ON incidents (status, created_at DESC);
CREATE INDEX idx_incidents_category ON incidents (category) WHERE category IS NOT NULL;

CREATE TABLE incident_history (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    incident_id BIGINT NOT NULL,
    user_id BIGINT,
    previous_status VARCHAR(40),
    new_status VARCHAR(40) NOT NULL,
    observation TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_incident_history_incident FOREIGN KEY (incident_id)
        REFERENCES incidents (id),
    CONSTRAINT fk_incident_history_user FOREIGN KEY (user_id)
        REFERENCES users (id) ON DELETE SET NULL,
    CONSTRAINT ck_incident_history_previous_status CHECK (
        previous_status IS NULL OR previous_status IN (
            'RECIBIDA',
            'PENDIENTE_EVALUACION_TECNICA',
            'EN_DIAGNOSTICO',
            'EN_REPARACION',
            'LISTA_PARA_ENTREGA',
            'ENTREGADA',
            'CANCELADA'
        )
    ),
    CONSTRAINT ck_incident_history_new_status CHECK (
        new_status IN (
            'RECIBIDA',
            'PENDIENTE_EVALUACION_TECNICA',
            'EN_DIAGNOSTICO',
            'EN_REPARACION',
            'LISTA_PARA_ENTREGA',
            'ENTREGADA',
            'CANCELADA'
        )
    )
);

CREATE INDEX idx_incident_history_incident_created_at
    ON incident_history (incident_id, created_at DESC);
CREATE INDEX idx_incident_history_user_created_at
    ON incident_history (user_id, created_at DESC)
    WHERE user_id IS NOT NULL;
