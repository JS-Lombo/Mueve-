package com.mueve.app.autorizacion.usuariosistema.command.shared.domain.evento;

import com.mueve.app.shared.domain.evento.EventoDeDominio;

import java.time.Instant;
import java.util.UUID;

/**
 * A una cuenta se le retiró un rol.
 */
public record RolRetiradoDeUsuarioSistema(UUID usuarioSistemaId, UUID rolId, Instant ocurridoEn)
        implements EventoDeDominio {
}
