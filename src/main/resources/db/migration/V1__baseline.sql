-- Ausgangsstand (Baseline): das Schema, wie Hibernate es mit ddl-auto aus den Entities angelegt hat.
-- Bestehende Datenbanken (Produktion, staging) führen diese Datei NICHT aus: Flyway markiert sie dort
-- beim ersten Start nur als erledigt (spring.flyway.baseline-on-migrate, Version 1).
-- Leere Datenbanken (lokal, neue Umgebungen) bekommen sie komplett.
-- Diese Datei nie mehr ändern – jede Änderung kommt als neue Datei V<n>__beschreibung.sql dazu.

CREATE TABLE ai_assessment (
    id bigint NOT NULL,
    owner_id bigint NOT NULL,
    updated_at timestamp(6) with time zone NOT NULL,
    status character varying(20),
    note character varying(300),
    CONSTRAINT ai_assessment_status_check CHECK (((status)::text = ANY ((ARRAY['TOO_LITTLE'::character varying, 'ON_TRACK'::character varying, 'A_BIT_MUCH'::character varying, 'TOO_MUCH'::character varying, 'RESTING'::character varying])::text[])))
);

CREATE SEQUENCE ai_assessment_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

CREATE TABLE app_user (
    ai_mode_enabled boolean DEFAULT false NOT NULL,
    created_at timestamp(6) with time zone,
    id bigint NOT NULL,
    password_changed_at timestamp(6) with time zone,
    email character varying(255) NOT NULL,
    password_hash character varying(255) NOT NULL
);

CREATE SEQUENCE app_user_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

CREATE TABLE athlete (
    dismissed_suggested_ftp integer,
    friday double precision,
    ftp integer,
    load_anchor_date date,
    load_anchor_fatigue double precision,
    load_anchor_fitness double precision,
    max_heart_rate integer,
    monday double precision,
    saturday double precision,
    suggested_ftp integer,
    suggested_ftp_from_test boolean,
    sunday double precision,
    threshold_heart_rate integer,
    thursday double precision,
    tuesday double precision,
    wednesday double precision,
    weight_kg double precision NOT NULL,
    event_id bigint,
    id bigint NOT NULL,
    owner_id bigint,
    heart_rate_zone_starts character varying(255),
    level character varying(255) NOT NULL,
    power_zone_starts character varying(255),
    suggested_ftp_note character varying(255),
    training_goal character varying(255) DEFAULT 'EVENT'::character varying NOT NULL,
    training_mode character varying(255) DEFAULT 'POWER'::character varying,
    CONSTRAINT athlete_ftp_check CHECK (((ftp >= 50) AND (ftp <= 600))),
    CONSTRAINT athlete_level_check CHECK (((level)::text = ANY ((ARRAY['BEGINNER'::character varying, 'HOBBY'::character varying, 'AMBITIOUS'::character varying, 'PERFORMANCE'::character varying])::text[]))),
    CONSTRAINT athlete_max_heart_rate_check CHECK (((max_heart_rate <= 230) AND (max_heart_rate >= 120))),
    CONSTRAINT athlete_threshold_heart_rate_check CHECK (((threshold_heart_rate >= 100) AND (threshold_heart_rate <= 220))),
    CONSTRAINT athlete_training_goal_check CHECK (((training_goal)::text = ANY ((ARRAY['EVENT'::character varying, 'FTP'::character varying, 'ENDURANCE'::character varying, 'FITNESS'::character varying, 'CLIMBING'::character varying])::text[]))),
    CONSTRAINT athlete_training_mode_check CHECK (((training_mode)::text = ANY ((ARRAY['POWER'::character varying, 'HEART_RATE'::character varying])::text[])))
);

CREATE SEQUENCE athlete_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

CREATE TABLE custom_workout (
    deleted boolean NOT NULL,
    created_at timestamp(6) with time zone,
    id bigint NOT NULL,
    owner_id bigint NOT NULL,
    title character varying(80) NOT NULL,
    description character varying(500),
    steps character varying(4000),
    type character varying(255),
    CONSTRAINT custom_workout_type_check CHECK (((type)::text = ANY ((ARRAY['RECOVERY'::character varying, 'ENDURANCE'::character varying, 'LONG_RIDE'::character varying, 'TEMPO'::character varying, 'SWEET_SPOT'::character varying, 'THRESHOLD'::character varying, 'OVER_UNDER'::character varying, 'VO2MAX'::character varying, 'ANAEROBIC'::character varying, 'SPRINT'::character varying, 'FTP_TEST'::character varying])::text[])))
);

CREATE SEQUENCE custom_workout_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

CREATE TABLE daily_health (
    active_energy_kcal integer,
    date date NOT NULL,
    hrv_ms integer,
    hrv_sdnn_ms integer,
    resting_heart_rate integer,
    sleep_minutes integer,
    sleep_score integer,
    steps integer,
    id bigint NOT NULL,
    owner_id bigint NOT NULL,
    updated_at timestamp(6) with time zone
);

CREATE SEQUENCE daily_health_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

CREATE TABLE extra_ride (
    adaptation_applied boolean NOT NULL,
    date date,
    distance_km double precision,
    duration_minutes integer,
    tss integer,
    tss_from_duration boolean DEFAULT false NOT NULL,
    tss_from_heart_rate boolean DEFAULT false NOT NULL,
    athlete_id bigint NOT NULL,
    id bigint NOT NULL,
    activity_id character varying(255),
    sport character varying(255),
    CONSTRAINT extra_ride_sport_check CHECK (((sport)::text = ANY ((ARRAY['RIDE'::character varying, 'RUN'::character varying, 'SWIM'::character varying, 'WALK'::character varying, 'HIKE'::character varying, 'STRENGTH'::character varying, 'OTHER'::character varying])::text[])))
);

CREATE SEQUENCE extra_ride_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

CREATE TABLE feedback (
    author_id bigint NOT NULL,
    created_at timestamp(6) with time zone,
    done_at timestamp(6) with time zone,
    id bigint NOT NULL,
    page character varying(200),
    message character varying(2000) NOT NULL
);

CREATE SEQUENCE feedback_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

CREATE TABLE health_connection (
    last_chars character varying(4) NOT NULL,
    consent_at timestamp(6) with time zone NOT NULL,
    id bigint NOT NULL,
    last_upload_at timestamp(6) with time zone,
    owner_id bigint NOT NULL,
    key_hash character varying(64) NOT NULL
);

CREATE SEQUENCE health_connection_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

CREATE TABLE intervals_connection (
    auto_sync boolean DEFAULT true NOT NULL,
    connected_at timestamp(6) with time zone,
    id bigint NOT NULL,
    last_synced_at timestamp(6) with time zone,
    owner_id bigint NOT NULL,
    encrypted_api_key character varying(512) NOT NULL,
    intervals_athlete_id character varying(255) NOT NULL
);

CREATE SEQUENCE intervals_connection_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

CREATE TABLE invitation (
    last_chars character varying(4) NOT NULL,
    created_at timestamp(6) with time zone NOT NULL,
    expires_at timestamp(6) with time zone NOT NULL,
    id bigint NOT NULL,
    revoked_at timestamp(6) with time zone,
    used_at timestamp(6) with time zone,
    used_by_id bigint,
    code_hash character varying(64) NOT NULL,
    note character varying(255)
);

CREATE SEQUENCE invitation_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

CREATE TABLE oauth_client (
    created_at timestamp(6) with time zone,
    name character varying(200),
    client_id character varying(255) NOT NULL
);

CREATE TABLE oauth_client_redirect_uris (
    oauth_client_client_id character varying(255) NOT NULL,
    redirect_uris character varying(255)
);

CREATE TABLE oauth_code (
    expires_at timestamp(6) with time zone,
    user_id bigint,
    client_id character varying(255),
    code_challenge character varying(255),
    code_hash character varying(255) NOT NULL,
    redirect_uri character varying(255),
    scope character varying(255)
);

CREATE TABLE oauth_token (
    revoked boolean NOT NULL,
    access_expires_at timestamp(6) with time zone,
    created_at timestamp(6) with time zone,
    id bigint NOT NULL,
    last_used_at timestamp(6) with time zone,
    refresh_expires_at timestamp(6) with time zone,
    user_id bigint,
    access_hash character varying(255),
    client_id character varying(255),
    refresh_hash character varying(255),
    scope character varying(255)
);

CREATE SEQUENCE oauth_token_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

CREATE TABLE password_reset_token (
    expires_at timestamp(6) with time zone NOT NULL,
    id bigint NOT NULL,
    used_at timestamp(6) with time zone,
    user_id bigint NOT NULL,
    token_hash character varying(64) NOT NULL
);

CREATE SEQUENCE password_reset_token_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

CREATE TABLE pending_registration (
    expires_at timestamp(6) with time zone NOT NULL,
    id bigint NOT NULL,
    token_hash character varying(64) NOT NULL,
    email character varying(255) NOT NULL,
    password_hash character varying(255) NOT NULL
);

CREATE SEQUENCE pending_registration_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

CREATE TABLE plan_ai_week_phase (
    week_start date NOT NULL,
    training_plan_id bigint NOT NULL,
    phase character varying(255),
    CONSTRAINT plan_ai_week_phase_phase_check CHECK (((phase)::text = ANY ((ARRAY['BASE'::character varying, 'BUILD'::character varying, 'PEAK'::character varying, 'TAPER'::character varying, 'RECOVERY'::character varying])::text[])))
);

CREATE TABLE plan_week_availability (
    friday double precision,
    monday double precision,
    saturday double precision,
    sunday double precision,
    thursday double precision,
    tuesday double precision,
    wednesday double precision,
    week_start date NOT NULL,
    training_plan_id bigint NOT NULL
);

CREATE TABLE planned_workout (
    activity_confirmed boolean,
    actual_distance_km double precision,
    actual_duration_minutes integer,
    actual_tss integer,
    actual_tss_from_heart_rate boolean DEFAULT false NOT NULL,
    adaptation_applied boolean DEFAULT false NOT NULL,
    ai_decided boolean DEFAULT false NOT NULL,
    completed boolean NOT NULL,
    date date,
    duration_minutes integer,
    original_duration_minutes integer,
    rating integer,
    id bigint NOT NULL,
    original_workout_id bigint,
    plan_id bigint NOT NULL,
    player_started_at timestamp(6) with time zone,
    workout_id bigint,
    activity_id character varying(255),
    adjustment_note character varying(255),
    original_title character varying(255),
    phase character varying(255),
    rejected_activity_id character varying(255),
    skip_reason character varying(255),
    CONSTRAINT planned_workout_phase_check CHECK (((phase)::text = ANY ((ARRAY['BASE'::character varying, 'BUILD'::character varying, 'PEAK'::character varying, 'TAPER'::character varying, 'RECOVERY'::character varying])::text[]))),
    CONSTRAINT planned_workout_rating_check CHECK (((rating >= 1) AND (rating <= 10))),
    CONSTRAINT planned_workout_skip_reason_check CHECK (((skip_reason)::text = ANY ((ARRAY['NO_TIME'::character varying, 'SICK'::character varying, 'TIRED'::character varying, 'INJURED'::character varying, 'OTHER'::character varying, 'PAUSE'::character varying])::text[])))
);

CREATE SEQUENCE planned_workout_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

CREATE TABLE race_event (
    date date NOT NULL,
    distance_km double precision NOT NULL,
    elevation_meters integer NOT NULL,
    athlete_id bigint NOT NULL,
    id bigint NOT NULL,
    name character varying(80) NOT NULL,
    goal character varying(255),
    type character varying(255),
    CONSTRAINT race_event_goal_check CHECK (((goal)::text = ANY ((ARRAY['FINISH'::character varying, 'GOOD_TIME'::character varying, 'COMPETE'::character varying])::text[]))),
    CONSTRAINT race_event_type_check CHECK (((type)::text = ANY ((ARRAY['GRAN_FONDO'::character varying, 'ROAD_RACE'::character varying, 'CRITERIUM'::character varying, 'TIME_TRIAL'::character varying, 'GRAVEL'::character varying, 'ULTRA'::character varying, 'BIKEPACKING'::character varying])::text[])))
);

CREATE SEQUENCE race_event_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

CREATE TABLE strava_connection (
    upload_rides boolean DEFAULT false NOT NULL,
    write_descriptions boolean DEFAULT false NOT NULL,
    connected_at timestamp(6) with time zone,
    expires_at timestamp(6) with time zone,
    id bigint NOT NULL,
    last_sync_at timestamp(6) with time zone,
    owner_id bigint NOT NULL,
    strava_athlete_id bigint,
    encrypted_access_token character varying(1024) NOT NULL,
    encrypted_refresh_token character varying(1024) NOT NULL,
    athlete_name character varying(255),
    scope character varying(255)
);

CREATE SEQUENCE strava_connection_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

CREATE TABLE target_event (
    date date NOT NULL,
    distance_km double precision NOT NULL,
    elevation_meters integer NOT NULL,
    id bigint NOT NULL,
    goal character varying(255),
    name character varying(255) NOT NULL,
    type character varying(255),
    CONSTRAINT target_event_goal_check CHECK (((goal)::text = ANY ((ARRAY['FINISH'::character varying, 'GOOD_TIME'::character varying, 'COMPETE'::character varying])::text[]))),
    CONSTRAINT target_event_type_check CHECK (((type)::text = ANY ((ARRAY['GRAN_FONDO'::character varying, 'ROAD_RACE'::character varying, 'CRITERIUM'::character varying, 'TIME_TRIAL'::character varying, 'GRAVEL'::character varying, 'ULTRA'::character varying, 'BIKEPACKING'::character varying])::text[])))
);

CREATE SEQUENCE target_event_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

CREATE TABLE training_plan (
    actuals_fingerprint integer,
    last_adapted_monday date,
    reentry_monday date,
    reentry_weeks integer,
    sick_since date,
    start_date date,
    athlete_id bigint NOT NULL,
    id bigint NOT NULL,
    week_phases_set_at timestamp(6) with time zone,
    calendar_token character varying(255)
);

CREATE SEQUENCE training_plan_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

CREATE TABLE wellness_import (
    history_from date,
    consent_at timestamp(6) with time zone NOT NULL,
    id bigint NOT NULL,
    last_import_at timestamp(6) with time zone,
    owner_id bigint NOT NULL,
    shared_with_ai_at timestamp(6) with time zone
);

CREATE SEQUENCE wellness_import_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

ALTER TABLE ONLY ai_assessment
    ADD CONSTRAINT ai_assessment_owner_id_key UNIQUE (owner_id);

ALTER TABLE ONLY ai_assessment
    ADD CONSTRAINT ai_assessment_pkey PRIMARY KEY (id);

ALTER TABLE ONLY app_user
    ADD CONSTRAINT app_user_email_key UNIQUE (email);

ALTER TABLE ONLY app_user
    ADD CONSTRAINT app_user_pkey PRIMARY KEY (id);

ALTER TABLE ONLY athlete
    ADD CONSTRAINT athlete_event_id_key UNIQUE (event_id);

ALTER TABLE ONLY athlete
    ADD CONSTRAINT athlete_owner_id_key UNIQUE (owner_id);

ALTER TABLE ONLY athlete
    ADD CONSTRAINT athlete_pkey PRIMARY KEY (id);

ALTER TABLE ONLY custom_workout
    ADD CONSTRAINT custom_workout_pkey PRIMARY KEY (id);

ALTER TABLE ONLY daily_health
    ADD CONSTRAINT daily_health_owner_id_date_key UNIQUE (owner_id, date);

ALTER TABLE ONLY daily_health
    ADD CONSTRAINT daily_health_pkey PRIMARY KEY (id);

ALTER TABLE ONLY extra_ride
    ADD CONSTRAINT extra_ride_pkey PRIMARY KEY (id);

ALTER TABLE ONLY feedback
    ADD CONSTRAINT feedback_pkey PRIMARY KEY (id);

ALTER TABLE ONLY health_connection
    ADD CONSTRAINT health_connection_key_hash_key UNIQUE (key_hash);

ALTER TABLE ONLY health_connection
    ADD CONSTRAINT health_connection_owner_id_key UNIQUE (owner_id);

ALTER TABLE ONLY health_connection
    ADD CONSTRAINT health_connection_pkey PRIMARY KEY (id);

ALTER TABLE ONLY intervals_connection
    ADD CONSTRAINT intervals_connection_owner_id_key UNIQUE (owner_id);

ALTER TABLE ONLY intervals_connection
    ADD CONSTRAINT intervals_connection_pkey PRIMARY KEY (id);

ALTER TABLE ONLY invitation
    ADD CONSTRAINT invitation_code_hash_key UNIQUE (code_hash);

ALTER TABLE ONLY invitation
    ADD CONSTRAINT invitation_pkey PRIMARY KEY (id);

ALTER TABLE ONLY oauth_client
    ADD CONSTRAINT oauth_client_pkey PRIMARY KEY (client_id);

ALTER TABLE ONLY oauth_code
    ADD CONSTRAINT oauth_code_pkey PRIMARY KEY (code_hash);

ALTER TABLE ONLY oauth_token
    ADD CONSTRAINT oauth_token_access_hash_key UNIQUE (access_hash);

ALTER TABLE ONLY oauth_token
    ADD CONSTRAINT oauth_token_pkey PRIMARY KEY (id);

ALTER TABLE ONLY oauth_token
    ADD CONSTRAINT oauth_token_refresh_hash_key UNIQUE (refresh_hash);

ALTER TABLE ONLY password_reset_token
    ADD CONSTRAINT password_reset_token_pkey PRIMARY KEY (id);

ALTER TABLE ONLY password_reset_token
    ADD CONSTRAINT password_reset_token_token_hash_key UNIQUE (token_hash);

ALTER TABLE ONLY pending_registration
    ADD CONSTRAINT pending_registration_pkey PRIMARY KEY (id);

ALTER TABLE ONLY pending_registration
    ADD CONSTRAINT pending_registration_token_hash_key UNIQUE (token_hash);

ALTER TABLE ONLY plan_ai_week_phase
    ADD CONSTRAINT plan_ai_week_phase_pkey PRIMARY KEY (week_start, training_plan_id);

ALTER TABLE ONLY plan_week_availability
    ADD CONSTRAINT plan_week_availability_pkey PRIMARY KEY (week_start, training_plan_id);

ALTER TABLE ONLY planned_workout
    ADD CONSTRAINT planned_workout_pkey PRIMARY KEY (id);

ALTER TABLE ONLY race_event
    ADD CONSTRAINT race_event_pkey PRIMARY KEY (id);

ALTER TABLE ONLY strava_connection
    ADD CONSTRAINT strava_connection_owner_id_key UNIQUE (owner_id);

ALTER TABLE ONLY strava_connection
    ADD CONSTRAINT strava_connection_pkey PRIMARY KEY (id);

ALTER TABLE ONLY target_event
    ADD CONSTRAINT target_event_pkey PRIMARY KEY (id);

ALTER TABLE ONLY training_plan
    ADD CONSTRAINT training_plan_athlete_id_key UNIQUE (athlete_id);

ALTER TABLE ONLY training_plan
    ADD CONSTRAINT training_plan_calendar_token_key UNIQUE (calendar_token);

ALTER TABLE ONLY training_plan
    ADD CONSTRAINT training_plan_pkey PRIMARY KEY (id);

ALTER TABLE ONLY wellness_import
    ADD CONSTRAINT wellness_import_owner_id_key UNIQUE (owner_id);

ALTER TABLE ONLY wellness_import
    ADD CONSTRAINT wellness_import_pkey PRIMARY KEY (id);

ALTER TABLE ONLY race_event
    ADD CONSTRAINT fk1157c17t3dnom9rbajjef5uuk FOREIGN KEY (athlete_id) REFERENCES athlete(id);

ALTER TABLE ONLY daily_health
    ADD CONSTRAINT fk2qxxcoolwparbdqfx4o8f7r1t FOREIGN KEY (owner_id) REFERENCES app_user(id);

ALTER TABLE ONLY ai_assessment
    ADD CONSTRAINT fk45fv0k75rs1xo078mkuk2wwt9 FOREIGN KEY (owner_id) REFERENCES app_user(id);

ALTER TABLE ONLY athlete
    ADD CONSTRAINT fk47i64l2xwagpxlkhorlv5as09 FOREIGN KEY (owner_id) REFERENCES app_user(id);

ALTER TABLE ONLY health_connection
    ADD CONSTRAINT fk5b955uowthtnruo1mp9nhwd16 FOREIGN KEY (owner_id) REFERENCES app_user(id);

ALTER TABLE ONLY strava_connection
    ADD CONSTRAINT fk6gajd3xllmk9pbv3vkoga0hlv FOREIGN KEY (owner_id) REFERENCES app_user(id);

ALTER TABLE ONLY custom_workout
    ADD CONSTRAINT fk71bqes2iohkhsq4pewbwdeaaa FOREIGN KEY (owner_id) REFERENCES app_user(id);

ALTER TABLE ONLY training_plan
    ADD CONSTRAINT fk8otvrrkawm784195po9cyo7l0 FOREIGN KEY (athlete_id) REFERENCES athlete(id);

ALTER TABLE ONLY feedback
    ADD CONSTRAINT fkam4ucbaxsr3dfo8ib1aca29ew FOREIGN KEY (author_id) REFERENCES app_user(id);

ALTER TABLE ONLY wellness_import
    ADD CONSTRAINT fkecxhwkjssp3m5yccaxfba2aru FOREIGN KEY (owner_id) REFERENCES app_user(id);

ALTER TABLE ONLY extra_ride
    ADD CONSTRAINT fkg5ocg0oydum69q3ubb3ieersb FOREIGN KEY (athlete_id) REFERENCES athlete(id);

ALTER TABLE ONLY planned_workout
    ADD CONSTRAINT fkhwq3s8ta5sgy2hqyqvmt7kjny FOREIGN KEY (plan_id) REFERENCES training_plan(id);

ALTER TABLE ONLY oauth_client_redirect_uris
    ADD CONSTRAINT fkj1gfq1b0q9mvgbr14uc6c3rfd FOREIGN KEY (oauth_client_client_id) REFERENCES oauth_client(client_id);

ALTER TABLE ONLY plan_ai_week_phase
    ADD CONSTRAINT fkjs9xvfa3lbohq3y1kjg2gxh7h FOREIGN KEY (training_plan_id) REFERENCES training_plan(id);

ALTER TABLE ONLY password_reset_token
    ADD CONSTRAINT fkli7wollcmb8tibymo3s94o57h FOREIGN KEY (user_id) REFERENCES app_user(id);

ALTER TABLE ONLY athlete
    ADD CONSTRAINT fklxcitp1ofh9h5bn2dpogayup3 FOREIGN KEY (event_id) REFERENCES target_event(id);

ALTER TABLE ONLY plan_week_availability
    ADD CONSTRAINT fknvj27y8nc5lur1e9y0ynq6vxl FOREIGN KEY (training_plan_id) REFERENCES training_plan(id);

ALTER TABLE ONLY invitation
    ADD CONSTRAINT fkpp6s2addxo4psde07nbbjiloh FOREIGN KEY (used_by_id) REFERENCES app_user(id);

ALTER TABLE ONLY intervals_connection
    ADD CONSTRAINT fkr4vu5md9ut2v2gmfs0l4xh1xr FOREIGN KEY (owner_id) REFERENCES app_user(id);
