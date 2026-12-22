package com.mueve.app.autorizacion.usuariosistema.command.shared.domain.evento;

import com.mueve.app.autorizacion.shared.domain.Permiso;
import com.mueve.app.shared.domain.evento.EventoDeDominio;

import java.time.Instant;
import java.util.UUID;

/**
 * Se quitó la excepción de un permiso de una cuenta: vuelve a tenerlo solo si sus roles se lo dan.
 */
public record PermisoRestablecidoEnUsuarioSistema(UUID usuarioSistemaId, Permiso permiso, Instant ocurridoEn)
        implements EventoDeDominio {
}
