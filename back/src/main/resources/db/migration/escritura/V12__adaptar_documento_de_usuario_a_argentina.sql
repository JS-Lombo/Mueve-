-- Los documentos de identidad pasan a ser los de Argentina: DNI (argentinos y extranjeros con residencia) y
-- pasaporte (extranjeros sin DNI). Los tipos anteriores se convierten al más cercano.
ALTER TABLE autenticacion.usuario DROP CONSTRAINT ck_usuario_tipo_documento;

UPDATE autenticacion.usuario SET tipo_documento = 'DNI'
WHERE tipo_documento IN ('CEDULA_CIUDADANIA', 'TARJETA_IDENTIDAD');

UPDATE autenticacion.usuario SET tipo_documento = 'PASAPORTE'
WHERE tipo_documento = 'CEDULA_EXTRANJERIA';

ALTER TABLE autenticacion.usuario
    ADD CONSTRAINT ck_usuario_tipo_documento CHECK (tipo_documento IN ('DNI', 'PASAPORTE'));
