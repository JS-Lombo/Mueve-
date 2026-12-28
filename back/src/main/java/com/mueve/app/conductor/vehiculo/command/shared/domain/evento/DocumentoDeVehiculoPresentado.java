package com.mueve.app.conductor.vehiculo.command.shared.domain.evento;

import com.mueve.app.conductor.vehiculo.command.shared.domain.TipoDocumentoVehiculo;
import com.mueve.app.shared.domain.evento.EventoDeDominio;

import java.time.Instant;
import java.util.UUID;

/**
 * Se presentó un documento nuevo del vehículo, que espera revisión.
 */
public record DocumentoDeVehiculoPresentado(UUID vehiculoId, TipoDocumentoVehiculo tipo, UUID presentacionId,
                                             Instant ocurridoEn) implements EventoDeDominio {
}
