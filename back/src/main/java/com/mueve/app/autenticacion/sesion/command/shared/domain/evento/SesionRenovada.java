package com.mueve.app.autenticacion.sesion.command.shared.domain.evento;

import com.mueve.app.shared.domain.evento.EventoDeDominio;

import java.time.Instant;
import java.util.UUID;

/**
 * Se rotó el refresh token de una sesión y se extendió su vencimiento.
 */
public record SesionRenovada(UUID sesionId, Instant venceEn, Instant ocurridoEn) implements EventoDeDominio {
}
