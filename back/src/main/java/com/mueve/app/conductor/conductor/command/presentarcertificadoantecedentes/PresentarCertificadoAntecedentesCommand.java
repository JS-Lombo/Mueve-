package com.mueve.app.conductor.conductor.command.presentarcertificadoantecedentes;

import java.time.LocalDate;
import java.util.UUID;

/**
 * El conductor presenta su certificado de antecedentes penales.
 *
 * @param usuarioId   quien está autenticado; nunca un dato que envíe la app
 * @param certificado el PDF original que emitió el Registro Nacional de Reincidencia
 */
public record PresentarCertificadoAntecedentesCommand(UUID usuarioId, String numero, LocalDate emision, byte[] certificado) {
}
