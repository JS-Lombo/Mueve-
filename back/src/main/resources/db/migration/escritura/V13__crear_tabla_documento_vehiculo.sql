-- Cada presentación de un documento del vehículo y su revisión, igual que documento_conductor.
-- numero: número de póliza (SEGURO) o de cédula (CEDULA). La revisión técnica no tiene número.
-- revisado_por referencia a autenticacion.usuario solo por identidad (sin FK entre bounded contexts).
CREATE TABLE conductor.documento_vehiculo (
    id                    UUID         PRIMARY KEY,
    vehiculo_id           UUID         NOT NULL,
    tipo                  VARCHAR(20)  NOT NULL,
    orden                 INTEGER      NOT NULL,
    numero                VARCHAR(30),
    aseguradora           VARCHAR(80),
    tipo_revision_tecnica VARCHAR(3),
    conductor_es_titular  BOOLEAN,
    fecha_vencimiento     DATE,
    presentado_en         TIMESTAMPTZ  NOT NULL,
    estado                VARCHAR(20)  NOT NULL,
    revisado_por          UUID,
    revisado_en           TIMESTAMPTZ,
    causa_rechazo         VARCHAR(30),
    detalle_rechazo       VARCHAR(255),
    CONSTRAINT uk_documento_vehiculo_orden UNIQUE (vehiculo_id, tipo, orden),
    CONSTRAINT fk_documento_vehiculo_vehiculo
        FOREIGN KEY (vehiculo_id) REFERENCES conductor.vehiculo (id) ON DELETE CASCADE,
    CONSTRAINT ck_documento_vehiculo_tipo CHECK (tipo IN ('SEGURO', 'REVISION_TECNICA', 'CEDULA')),
    CONSTRAINT ck_documento_vehiculo_tipo_revision_tecnica CHECK (tipo_revision_tecnica IN ('VTV', 'RTO')),
    CONSTRAINT ck_documento_vehiculo_datos CHECK (
        (tipo = 'REVISION_TECNICA') = (numero IS NULL)
        AND (tipo = 'SEGURO') = (aseguradora IS NOT NULL)
        AND (tipo = 'REVISION_TECNICA') = (tipo_revision_tecnica IS NOT NULL)
        AND (tipo = 'CEDULA') = (conductor_es_titular IS NOT NULL)
        AND (tipo = 'CEDULA') = (fecha_vencimiento IS NULL)),
    CONSTRAINT ck_documento_vehiculo_estado CHECK (estado IN ('PENDIENTE', 'APROBADO', 'RECHAZADO')),
    CONSTRAINT ck_documento_vehiculo_revision CHECK (
        (estado = 'PENDIENTE') = (revisado_por IS NULL) AND (estado = 'PENDIENTE') = (revisado_en IS NULL)),
    CONSTRAINT ck_documento_vehiculo_rechazo CHECK (
        (estado = 'RECHAZADO') = (causa_rechazo IS NOT NULL)
        AND (detalle_rechazo IS NULL OR causa_rechazo IS NOT NULL))
);

-- Bandeja de revisión: lo pendiente, de lo más viejo a lo más nuevo.
CREATE INDEX ix_documento_vehiculo_pendiente ON conductor.documento_vehiculo (presentado_en)
    WHERE estado = 'PENDIENTE';

-- Los documentos ya cargados pasan como pendientes: nadie los había revisado.
INSERT INTO conductor.documento_vehiculo
    (id, vehiculo_id, tipo, orden, numero, aseguradora, fecha_vencimiento, presentado_en, estado)
SELECT gen_random_uuid(), id, 'SEGURO', 0, numero_poliza_seguro, aseguradora, vencimiento_seguro, creado_en, 'PENDIENTE'
FROM conductor.vehiculo;

INSERT INTO conductor.documento_vehiculo
    (id, vehiculo_id, tipo, orden, tipo_revision_tecnica, fecha_vencimiento, presentado_en, estado)
SELECT gen_random_uuid(), id, 'REVISION_TECNICA', 0, tipo_revision_tecnica, vencimiento_revision_tecnica, creado_en,
       'PENDIENTE'
FROM conductor.vehiculo;

INSERT INTO conductor.documento_vehiculo
    (id, vehiculo_id, tipo, orden, numero, conductor_es_titular, presentado_en, estado)
SELECT gen_random_uuid(), id, 'CEDULA', 0, numero_cedula, conductor_es_titular, creado_en, 'PENDIENTE'
FROM conductor.vehiculo;

ALTER TABLE conductor.vehiculo
    DROP COLUMN aseguradora,
    DROP COLUMN numero_poliza_seguro,
    DROP COLUMN vencimiento_seguro,
    DROP COLUMN tipo_revision_tecnica,
    DROP COLUMN vencimiento_revision_tecnica,
    DROP COLUMN numero_cedula,
    DROP COLUMN conductor_es_titular;
