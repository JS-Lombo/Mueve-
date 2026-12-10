package com.mueve.app.autenticacion.usuario.command.shared.domain.evento;

import com.mueve.app.shared.domain.evento.EventoDeDominio;

import java.time.Instant;
import java.util.UUID;

/**
 * Se registró una nueva persona usuaria en Mueve.
 */
public record UsuarioRegistrado(UUID usuarioId, String correoElectronico, Instant ocurridoEn)
        implements EventoDeDominio {
}
