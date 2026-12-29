package com.mueve.app.conductor.conductor.command.aprobardocumento;

import com.mueve.app.conductor.conductor.command.shared.domain.TipoDocumentoConductor;

import java.util.UUID;

/**
 * Un revisor aprueba un documento del conductor.
 *
 * @param presentacionId la presentación que vio el revisor
 * @param revisorId      quien está autenticado; nunca un dato que envíe el panel
 */
public record AprobarDocumentoCommand(UUID conductorId, TipoDocumentoConductor tipo, UUID presentacionId,
                                      UUID revisorId) {
}
