package com.mueve.app.conductor.conductor.command.shared.domain.evento;

import com.mueve.app.conductor.conductor.command.shared.domain.EstadoConductor;
import com.mueve.app.shared.domain.evento.EventoDeDominio;

import java.time.Instant;
import java.util.UUID;

/**
 * Cambió el estado del conductor (habilitación, suspensión o rehabilitación).
 *
 * @param motivo motivo de la suspensión; {@code null} en las demás transiciones
 */
public record EstadoDeConductorCambiado(
        UUID conductorId,
        EstadoConductor estadoAnterior,
        EstadoConductor estadoNuevo,
        String motivo,
        Instant ocurridoEn) implements EventoDeDominio {
}
