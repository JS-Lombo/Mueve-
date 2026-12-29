package com.mueve.app.conductor.conductor.command.shared.domain.evento;

import com.mueve.app.conductor.conductor.command.shared.domain.TipoDocumentoConductor;
import com.mueve.app.conductor.shared.domain.revision.CausaDeRechazo;
import com.mueve.app.conductor.shared.domain.revision.EstadoDeRevision;
import com.mueve.app.conductor.shared.domain.revision.Revisor;
import com.mueve.app.shared.domain.evento.EventoDeDominio;

import java.time.Instant;
import java.util.UUID;

/**
 * Se aprobó o rechazó un documento del conductor.
 *
 * @param causaDeRechazo {@code null} si se aprobó
 */
public record DocumentoDeConductorRevisado(UUID conductorId, TipoDocumentoConductor tipo, UUID presentacionId,
                                           EstadoDeRevision resultado, CausaDeRechazo causaDeRechazo,
                                           Revisor revisor, Instant ocurridoEn) implements EventoDeDominio {
}
