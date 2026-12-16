-- Documentación del vehículo en Argentina: patente (dominio), seguro obligatorio, VTV/RTO y cédula.
-- Las columnas nuevas son NOT NULL: no hay vehículos cargados todavía (no existen casos de uso que los creen).

-- La placa colombiana pasa a ser la patente argentina (hasta 7 caracteres en formato Mercosur).
ALTER TABLE conductor.vehiculo RENAME COLUMN placa TO patente;
ALTER TABLE conductor.vehiculo ALTER COLUMN patente TYPE VARCHAR(7);
ALTER TABLE conductor.vehiculo RENAME CONSTRAINT uk_vehiculo_placa TO uk_vehiculo_patente;
ALTER TABLE conductor.vehiculo
    ADD CONSTRAINT ck_vehiculo_patente
        CHECK (patente ~ '^([A-Z]{3}[0-9]{3}|[A-Z]{2}[0-9]{3}[A-Z]{2}|[0-9]{3}[A-Z]{3}|[A-Z][0-9]{3}[A-Z]{3})$');

-- El SOAT pasa a ser el seguro obligatorio de responsabilidad civil (Ley 24.449, art. 68).
ALTER TABLE conductor.vehiculo RENAME COLUMN vencimiento_soat TO vencimiento_seguro;
ALTER TABLE conductor.vehiculo
    ADD COLUMN aseguradora          VARCHAR(80) NOT NULL,
    ADD COLUMN numero_poliza_seguro VARCHAR(30) NOT NULL;

-- La revisión técnico-mecánica pasa a ser la VTV o la RTO.
ALTER TABLE conductor.vehiculo RENAME COLUMN vencimiento_revision_tecnico_mecanica TO vencimiento_revision_tecnica;
ALTER TABLE conductor.vehiculo
    ADD COLUMN tipo_revision_tecnica VARCHAR(3) NOT NULL,
    ADD CONSTRAINT ck_vehiculo_tipo_revision_tecnica CHECK (tipo_revision_tecnica IN ('VTV', 'RTO'));

-- Cédula de identificación del vehículo: número y si el conductor es su titular o un autorizado.
ALTER TABLE conductor.vehiculo
    ADD COLUMN numero_cedula        VARCHAR(12) NOT NULL,
    ADD COLUMN conductor_es_titular BOOLEAN     NOT NULL;
