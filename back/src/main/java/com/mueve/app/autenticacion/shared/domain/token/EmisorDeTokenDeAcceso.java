package com.mueve.app.autenticacion.shared.domain.token;

import com.mueve.app.shared.domain.identificador.UsuarioId;

/**
 * Puerto de salida: emite el token de acceso de corta duración con el que una persona usa la API.
 *
 * <p>El token solo identifica a la persona: sus permisos se consultan en el servidor en cada request, así un
 * bloqueo o un permiso revocado se aplica sin esperar a que el token venza.
 */
public interface EmisorDeTokenDeAcceso {

    TokenDeAcceso emitirPara(UsuarioId usuarioId);
}
