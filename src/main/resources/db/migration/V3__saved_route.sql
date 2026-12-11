-- Gespeicherte Routen (Routen-Vorschläge, PR 107).
-- Ging dieser Stand noch mit ddl-auto=update live, hat Hibernate die Tabelle schon angelegt; daher nur, wenn sie fehlt.
CREATE TABLE IF NOT EXISTS saved_route (
    distance_meters integer NOT NULL,
    elevation_gain_meters integer NOT NULL,
    created_at timestamp(6) with time zone,
    id bigint NOT NULL,
    owner_id bigint NOT NULL,
    name character varying(80) NOT NULL,
    surface character varying(255),
    CONSTRAINT saved_route_pkey PRIMARY KEY (id),
    CONSTRAINT fk67r3sasm2ve2f4limhefx7jo9 FOREIGN KEY (owner_id) REFERENCES app_user(id)
);

CREATE SEQUENCE IF NOT EXISTS saved_route_seq START WITH 1 INCREMENT BY 50;

-- Enum-Listen-Regel wie in V2 (nur vorhanden, wenn Hibernate die Tabelle angelegt hat)
ALTER TABLE saved_route DROP CONSTRAINT IF EXISTS saved_route_surface_check;
