-- Rol de las personas de Mueve que aprueban o rechazan documentos. A diferencia de CLIENTE y CONDUCTOR, no se
-- obtiene al registrarse: hay que asignarlo (ver docs/modelo-dominio.md, "Roles iniciales").
INSERT INTO autorizacion.rol (id, version, creado_en, actualizado_en, nombre, descripcion)
VALUES ('0a7c1f5e-3b1d-4c55-9a51-6f2f0c1a0003', 0, now(), now(), 'REVISOR',
        'Persona de Mueve que revisa los documentos que presentan los conductores');

INSERT INTO autorizacion.rol_permiso (rol_id, permiso)
VALUES ('0a7c1f5e-3b1d-4c55-9a51-6f2f0c1a0003', 'CONDUCTOR_REVISAR_DOCUMENTOS');
