package com.mueve.app.autorizacion.usuariosistema.command.shared.domain.evento;

import com.mueve.app.autorizacion.shared.domain.Permiso;
import com.mueve.app.shared.domain.evento.EventoDeDominio;

import java.time.Instant;
import java.util.UUID;

/**
 * Se le revocó a una cuenta un permiso, aunque sus roles se lo den.
 */
public record PermisoRevocadoAUsuarioSistema(UUID usuarioSistemaId, Permiso permiso, String motivo, Instant ocurridoEn)
        implements EventoDeDominio {
}
