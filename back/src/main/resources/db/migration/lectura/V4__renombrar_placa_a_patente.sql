-- La placa colombiana pasa a ser la patente argentina (hasta 7 caracteres en formato Mercosur).
ALTER TABLE conductor.vista_vehiculo RENAME COLUMN placa TO patente;
ALTER TABLE conductor.vista_vehiculo ALTER COLUMN patente TYPE VARCHAR(7);
