package com.mueve.app.autorizacion.usuariosistema.command.shared.domain.evento;

import com.mueve.app.shared.domain.evento.EventoDeDominio;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

/**
 * Se creó la cuenta de una persona dentro de la aplicación, con sus roles iniciales.
 */
public record UsuarioSistemaCreado(UUID usuarioSistemaId, UUID usuarioId, Set<UUID> rolesIds, Instant ocurridoEn)
        implements EventoDeDominio {
}
