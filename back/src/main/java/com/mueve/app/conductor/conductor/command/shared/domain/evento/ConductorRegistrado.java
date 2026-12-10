package com.mueve.app.conductor.conductor.command.shared.domain.evento;

import com.mueve.app.shared.domain.evento.EventoDeDominio;

import java.time.Instant;
import java.util.UUID;

/**
 * Una persona usuaria se registró como conductor y queda pendiente de verificación.
 */
public record ConductorRegistrado(UUID conductorId, UUID usuarioId, Instant ocurridoEn) implements EventoDeDominio {
}
