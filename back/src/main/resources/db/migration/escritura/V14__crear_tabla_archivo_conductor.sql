-- Referencia a las fotos y los PDF de cada documento presentado. El contenido está en el almacén de archivos
-- (ver docs/almacenamiento.md): acá van su clave, tipo, tamaño y huella SHA-256.
-- presentacion_id es el id de documento_conductor; sin FK porque las dos tablas se escriben juntas con el agregado.
CREATE TABLE conductor.archivo_conductor (
    clave           VARCHAR(100) PRIMARY KEY,
    conductor_id    UUID         NOT NULL,
    presentacion_id UUID         NOT NULL,
    orden           INTEGER      NOT NULL,
    tipo            VARCHAR(10)  NOT NULL,
    tamano          BIGINT       NOT NULL,
    huella          VARCHAR(64)  NOT NULL,
    CONSTRAINT uk_archivo_conductor_orden UNIQUE (presentacion_id, orden),
    CONSTRAINT fk_archivo_conductor_conductor
        FOREIGN KEY (conductor_id) REFERENCES conductor.conductor (id) ON DELETE CASCADE,
    CONSTRAINT ck_archivo_conductor_tipo CHECK (tipo IN ('PDF', 'JPEG', 'PNG')),
    CONSTRAINT ck_archivo_conductor_tamano CHECK (tamano > 0)
);

CREATE INDEX ix_archivo_conductor_conductor ON conductor.archivo_conductor (conductor_id);

-- El conductor se registra con su identidad y presenta la licencia después.
ALTER TABLE conductor.conductor ALTER COLUMN numero_licencia DROP NOT NULL;
