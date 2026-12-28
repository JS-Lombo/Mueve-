package com.mueve.app.conductor.conductor.command.presentarlicencia;

import com.mueve.app.conductor.shared.domain.vo.ClaseLicencia;

import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

/**
 * El conductor presenta su Licencia Nacional de Conducir.
 *
 * @param usuarioId quien está autenticado; nunca un dato que envíe la app
 * @param frente    foto o PDF del frente de la licencia
 * @param dorso     foto o PDF del dorso de la licencia
 */
public record PresentarLicenciaCommand(UUID usuarioId, String numero, Set<ClaseLicencia> clases, LocalDate vencimiento,
                                       byte[] frente, byte[] dorso) {
}
