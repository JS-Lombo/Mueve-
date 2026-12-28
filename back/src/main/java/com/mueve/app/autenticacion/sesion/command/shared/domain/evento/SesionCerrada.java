package com.mueve.app.autenticacion.sesion.command.shared.domain.evento;

import com.mueve.app.autenticacion.sesion.command.shared.domain.MotivoDeCierreDeSesion;
import com.mueve.app.shared.domain.evento.EventoDeDominio;

import java.time.Instant;
import java.util.UUID;

/**
 * Una sesión dejó de valer antes de vencer.
 */
public record SesionCerrada(UUID sesionId, UUID usuarioId, MotivoDeCierreDeSesion motivo, Instant ocurridoEn)
        implements EventoDeDominio {
}
