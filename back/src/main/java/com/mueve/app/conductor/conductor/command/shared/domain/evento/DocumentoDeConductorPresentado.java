package com.mueve.app.conductor.conductor.command.shared.domain.evento;

import com.mueve.app.conductor.conductor.command.shared.domain.TipoDocumentoConductor;
import com.mueve.app.shared.domain.evento.EventoDeDominio;

import java.time.Instant;
import java.util.UUID;

/**
 * El conductor presentó un documento nuevo, que espera revisión.
 */
public record DocumentoDeConductorPresentado(UUID conductorId, TipoDocumentoConductor tipo, UUID presentacionId,
                                             Instant ocurridoEn) implements EventoDeDominio {
}
