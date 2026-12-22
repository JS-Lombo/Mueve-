-- Sesiones de las personas (agregado Sesion del bounded context autenticacion): el refresh token que permite
-- pedir nuevos tokens de acceso. Solo se guarda el SHA-256 del token vigente; los rotados no se guardan.
-- usuario_id referencia a autenticacion.usuario (mismo bounded context).
CREATE TABLE autenticacion.sesion (
    id                 UUID         PRIMARY KEY,
    version            BIGINT       NOT NULL,
    creado_en          TIMESTAMPTZ  NOT NULL,
    actualizado_en     TIMESTAMPTZ  NOT NULL,
    usuario_id         UUID         NOT NULL,
    hash_token_vigente VARCHAR(64)  NOT NULL,
    iniciada_en        TIMESTAMPTZ  NOT NULL,
    renovada_en        TIMESTAMPTZ  NOT NULL,
    vence_en           TIMESTAMPTZ  NOT NULL,
    cerrada_en         TIMESTAMPTZ,
    motivo_de_cierre   VARCHAR(30),
    CONSTRAINT fk_sesion_usuario FOREIGN KEY (usuario_id) REFERENCES autenticacion.usuario (id),
    CONSTRAINT ck_sesion_vencimiento CHECK (vence_en > iniciada_en),
    CONSTRAINT ck_sesion_motivo_de_cierre CHECK ((cerrada_en IS NULL) = (motivo_de_cierre IS NULL)),
    CONSTRAINT ck_sesion_motivo_de_cierre_valido
        CHECK (motivo_de_cierre IN ('CERRADA_POR_LA_PERSONA', 'TOKEN_REUTILIZADO'))
);

CREATE INDEX ix_sesion_usuario ON autenticacion.sesion (usuario_id);
