-- Documentación legal del conductor en Argentina: DNI, CUIL, clases de la Licencia Nacional de Conducir
-- y certificado de antecedentes penales (Registro Nacional de Reincidencia).
-- Las columnas nuevas son NOT NULL: no hay conductores cargados todavía (no existen casos de uso que los creen).
ALTER TABLE conductor.conductor
    ADD COLUMN dni                              VARCHAR(8)   NOT NULL,
    ADD COLUMN cuil                             VARCHAR(11)  NOT NULL,
    ADD COLUMN numero_certificado_antecedentes  VARCHAR(30)  NOT NULL,
    ADD COLUMN emision_certificado_antecedentes DATE         NOT NULL,
    ADD COLUMN registra_antecedentes            BOOLEAN      NOT NULL;

-- Las categorías colombianas (A1…C3) pasan a ser clases argentinas (A_1_1…E_1).
ALTER TABLE conductor.conductor RENAME COLUMN categorias_licencia TO clases_licencia;
ALTER TABLE conductor.conductor ALTER COLUMN clases_licencia TYPE VARCHAR(100);

ALTER TABLE conductor.conductor
    ADD CONSTRAINT uk_conductor_dni UNIQUE (dni),
    ADD CONSTRAINT uk_conductor_cuil UNIQUE (cuil),
    ADD CONSTRAINT ck_conductor_dni CHECK (dni ~ '^[1-9][0-9]{6,7}$'),
    ADD CONSTRAINT ck_conductor_cuil CHECK (cuil ~ '^(20|23|24|27)[0-9]{9}$');

-- En Argentina se dice "auto": el tipo de vehículo CARRO pasa a llamarse AUTO.
ALTER TABLE conductor.vehiculo DROP CONSTRAINT ck_vehiculo_tipo;
UPDATE conductor.vehiculo SET tipo = 'AUTO' WHERE tipo = 'CARRO';
ALTER TABLE conductor.vehiculo
    ADD CONSTRAINT ck_vehiculo_tipo CHECK (tipo IN ('MOTOCICLETA', 'AUTO', 'CAMIONETA', 'CAMION'));
