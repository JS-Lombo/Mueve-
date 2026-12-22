package com.mueve.app.autenticacion.sesion.command.shared.domain.evento;

import com.mueve.app.shared.domain.evento.EventoDeDominio;

import java.time.Instant;
import java.util.UUID;

/**
 * Una persona inició sesión en una app.
 */
public record SesionIniciada(UUID sesionId, UUID usuarioId, Instant venceEn, Instant ocurridoEn) implements EventoDeDominio {
}
