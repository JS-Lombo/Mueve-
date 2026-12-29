-- Un documento lo revisa una persona (revisado_por) o el sistema, con el verificador automático que lo comprobó
-- (verificado_por, por ejemplo RENAPER). Un documento revisado tiene uno y solo uno de los dos.
ALTER TABLE conductor.documento_conductor
    ADD COLUMN verificado_por VARCHAR(40),
    DROP CONSTRAINT ck_documento_conductor_revision,
    ADD CONSTRAINT ck_documento_conductor_revision CHECK (
        num_nonnulls(revisado_por, verificado_por) = CASE WHEN estado = 'PENDIENTE' THEN 0 ELSE 1 END
        AND (estado = 'PENDIENTE') = (revisado_en IS NULL));

ALTER TABLE conductor.documento_vehiculo
    ADD COLUMN verificado_por VARCHAR(40),
    DROP CONSTRAINT ck_documento_vehiculo_revision,
    ADD CONSTRAINT ck_documento_vehiculo_revision CHECK (
        num_nonnulls(revisado_por, verificado_por) = CASE WHEN estado = 'PENDIENTE' THEN 0 ELSE 1 END
        AND (estado = 'PENDIENTE') = (revisado_en IS NULL));
