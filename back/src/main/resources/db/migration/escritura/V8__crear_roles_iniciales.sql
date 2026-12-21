-- Roles con los que se registran las personas desde cada app (asignados por el servidor, nunca por la app).
-- Los permisos son nombres del enum Permiso. Los ids son fijos para poder referenciarlos en otras migraciones.
INSERT INTO autorizacion.rol (id, version, creado_en, actualizado_en, nombre, descripcion)
VALUES ('0a7c1f5e-3b1d-4c55-9a51-6f2f0c1a0001', 0, now(), now(), 'CLIENTE',
        'Persona que se registra en la app de clientes para solicitar envíos'),
       ('0a7c1f5e-3b1d-4c55-9a51-6f2f0c1a0002', 0, now(), now(), 'CONDUCTOR',
        'Persona que se registra en la app de conductores para realizar envíos');

INSERT INTO autorizacion.rol_permiso (rol_id, permiso)
VALUES ('0a7c1f5e-3b1d-4c55-9a51-6f2f0c1a0001', 'ENVIO_CREAR'),
       ('0a7c1f5e-3b1d-4c55-9a51-6f2f0c1a0001', 'ENVIO_CONSULTAR'),
       ('0a7c1f5e-3b1d-4c55-9a51-6f2f0c1a0001', 'PAGO_CONSULTAR'),
       ('0a7c1f5e-3b1d-4c55-9a51-6f2f0c1a0002', 'ENVIO_CONSULTAR'),
       ('0a7c1f5e-3b1d-4c55-9a51-6f2f0c1a0002', 'ENVIO_ACTUALIZAR_ESTADO');
