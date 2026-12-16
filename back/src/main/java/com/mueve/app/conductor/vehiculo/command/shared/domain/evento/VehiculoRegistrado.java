package com.mueve.app.conductor.vehiculo.command.shared.domain.evento;

import com.mueve.app.shared.domain.evento.EventoDeDominio;

import java.time.Instant;
import java.util.UUID;

/**
 * Un conductor registró su vehículo.
 */
public record VehiculoRegistrado(UUID vehiculoId, UUID conductorId, String patente, Instant ocurridoEn)
        implements EventoDeDominio {
}
