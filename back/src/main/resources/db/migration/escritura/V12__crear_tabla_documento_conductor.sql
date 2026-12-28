-- Cada presentación de un documento del conductor y su revisión. Guarda el historial: quién revisó, cuándo y, si
-- lo rechazó, por qué. Vale el último aprobado (ver HistorialDeDocumento).
-- numero: CUIL (IDENTIDAD), número de licencia (LICENCIA) o de certificado (ANTECEDENTES).
-- revisado_por referencia a autenticacion.usuario solo por identidad (sin FK entre bounded contexts).
CREATE TABLE conductor.documento_conductor (
    id                UUID         PRIMARY KEY,
    conductor_id      UUID         NOT NULL,
    tipo              VARCHAR(20)  NOT NULL,
    orden             INTEGER      NOT NULL,
    numero            VARCHAR(30)  NOT NULL,
    clases_licencia   VARCHAR(100),
    fecha_emision     DATE,
    fecha_vencimiento DATE,
    presentado_en     TIMESTAMPTZ  NOT NULL,
    estado            VARCHAR(20)  NOT NULL,
    revisado_por      UUID,
    revisado_en       TIMESTAMPTZ,
    causa_rechazo     VARCHAR(30),
    detalle_rechazo   VARCHAR(255),
    CONSTRAINT uk_documento_conductor_orden UNIQUE (conductor_id, tipo, orden),
    CONSTRAINT fk_documento_conductor_conductor
        FOREIGN KEY (conductor_id) REFERENCES conductor.conductor (id) ON DELETE CASCADE,
    CONSTRAINT ck_documento_conductor_tipo CHECK (tipo IN ('IDENTIDAD', 'LICENCIA', 'ANTECEDENTES')),
    CONSTRAINT ck_documento_conductor_datos CHECK (
        (tipo = 'LICENCIA') = (clases_licencia IS NOT NULL)
        AND (tipo = 'LICENCIA') = (fecha_vencimiento IS NOT NULL)
        AND (tipo = 'ANTECEDENTES') = (fecha_emision IS NOT NULL)),
    CONSTRAINT ck_documento_conductor_estado CHECK (estado IN ('PENDIENTE', 'APROBADO', 'RECHAZADO')),
    CONSTRAINT ck_documento_conductor_revision CHECK (
        (estado = 'PENDIENTE') = (revisado_por IS NULL) AND (estado = 'PENDIENTE') = (revisado_en IS NULL)),
    CONSTRAINT ck_documento_conductor_rechazo CHECK (
        (estado = 'RECHAZADO') = (causa_rechazo IS NOT NULL)
        AND (detalle_rechazo IS NULL OR causa_rechazo IS NOT NULL))
);

-- Bandeja de revisión: lo pendiente, de lo más viejo a lo más nuevo.
CREATE INDEX ix_documento_conductor_pendiente ON conductor.documento_conductor (presentado_en)
    WHERE estado = 'PENDIENTE';

-- Los documentos ya cargados pasan como pendientes: nadie los había revisado uno por uno.
INSERT INTO conductor.documento_conductor (id, conductor_id, tipo, orden, numero, presentado_en, estado)
SELECT gen_random_uuid(), id, 'IDENTIDAD', 0, cuil, creado_en, 'PENDIENTE' FROM conductor.conductor;

INSERT INTO conductor.documento_conductor
    (id, conductor_id, tipo, orden, numero, clases_licencia, fecha_vencimiento, presentado_en, estado)
SELECT gen_random_uuid(), id, 'LICENCIA', 0, numero_licencia, clases_licencia, vencimiento_licencia, creado_en,
       'PENDIENTE'
FROM conductor.conductor;

INSERT INTO conductor.documento_conductor
    (id, conductor_id, tipo, orden, numero, fecha_emision, presentado_en, estado)
SELECT gen_random_uuid(), id, 'ANTECEDENTES', 0, numero_certificado_antecedentes, emision_certificado_antecedentes,
       creado_en, 'PENDIENTE'
FROM conductor.conductor;

-- dni, cuil y numero_licencia quedan en conductor por sus restricciones UNIQUE.
ALTER TABLE conductor.conductor
    DROP COLUMN clases_licencia,
    DROP COLUMN vencimiento_licencia,
    DROP COLUMN numero_certificado_antecedentes,
    DROP COLUMN emision_certificado_antecedentes,
    DROP COLUMN registra_antecedentes;
