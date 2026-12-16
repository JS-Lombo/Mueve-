-- Cuenta de Google con la que se registró la persona (claim "sub" del token): la reconoce cuando vuelve a
-- entrar con Google aunque cambie su correo. Nula para quien se registra por otro medio.
ALTER TABLE autenticacion.usuario
    ADD COLUMN cuenta_google VARCHAR(255),
    ADD CONSTRAINT uk_usuario_cuenta_google UNIQUE (cuenta_google);
