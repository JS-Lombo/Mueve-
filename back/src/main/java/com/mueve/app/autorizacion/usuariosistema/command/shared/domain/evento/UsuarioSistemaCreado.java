package com.mueve.app.autorizacion.usuariosistema.command.shared.domain.evento;

import com.mueve.app.shared.domain.evento.EventoDeDominio;

import java.time.Instant;
import java.util.UUID;

/**
 * Se creó la cuenta de una persona dentro de la aplicación.
 */
public record UsuarioSistemaCreado(UUID usuarioSistemaId, UUID usuarioId, Instant ocurridoEn)
        implements EventoDeDominio {
}
