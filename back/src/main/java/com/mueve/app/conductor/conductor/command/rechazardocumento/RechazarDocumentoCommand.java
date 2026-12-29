package com.mueve.app.conductor.conductor.command.rechazardocumento;

import com.mueve.app.conductor.conductor.command.shared.domain.TipoDocumentoConductor;
import com.mueve.app.conductor.shared.domain.revision.CausaDeRechazo;

import java.util.UUID;

/**
 * Un revisor rechaza un documento del conductor.
 *
 * @param presentacionId la presentación que vio el revisor
 * @param revisorId      quien está autenticado; nunca un dato que envíe el panel
 * @param detalle        explicación para la persona; obligatoria solo si la causa es OTRA
 */
public record RechazarDocumentoCommand(UUID conductorId, TipoDocumentoConductor tipo, UUID presentacionId,
                                       UUID revisorId, CausaDeRechazo causa, String detalle) {
}
