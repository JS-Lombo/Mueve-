package com.mueve.app.conductor.vehiculo.command.shared.domain.evento;

import com.mueve.app.conductor.vehiculo.command.shared.domain.TipoDocumentoVehiculo;
import com.mueve.app.conductor.shared.domain.revision.CausaDeRechazo;
import com.mueve.app.conductor.shared.domain.revision.EstadoDeRevision;
import com.mueve.app.conductor.shared.domain.revision.Revisor;
import com.mueve.app.shared.domain.evento.EventoDeDominio;

import java.time.Instant;
import java.util.UUID;

/**
 * Se aprobó o rechazó un documento del vehículo.
 *
 * @param causaDeRechazo {@code null} si se aprobó
 */
public record DocumentoDeVehiculoRevisado(UUID vehiculoId, TipoDocumentoVehiculo tipo, UUID presentacionId,
                                           EstadoDeRevision resultado, CausaDeRechazo causaDeRechazo,
                                           Revisor revisor, Instant ocurridoEn) implements EventoDeDominio {
}
