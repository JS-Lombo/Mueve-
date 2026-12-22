package com.mueve.app.autorizacion.usuariosistema.command.shared.domain.evento;

import com.mueve.app.autorizacion.shared.domain.Permiso;
import com.mueve.app.shared.domain.evento.EventoDeDominio;

import java.time.Instant;
import java.util.UUID;

/**
 * Se le concedió a una cuenta un permiso por fuera de sus roles.
 */
public record PermisoConcedidoAUsuarioSistema(UUID usuarioSistemaId, Permiso permiso, String motivo, Instant ocurridoEn)
        implements EventoDeDominio {
}
