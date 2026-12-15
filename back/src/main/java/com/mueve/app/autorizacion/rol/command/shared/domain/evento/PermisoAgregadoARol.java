package com.mueve.app.autorizacion.rol.command.shared.domain.evento;

import com.mueve.app.autorizacion.shared.domain.Permiso;
import com.mueve.app.shared.domain.evento.EventoDeDominio;

import java.time.Instant;
import java.util.UUID;

/**
 * Un rol ganó un permiso: todas las cuentas con ese rol lo obtienen.
 */
public record PermisoAgregadoARol(UUID rolId, Permiso permiso, Instant ocurridoEn) implements EventoDeDominio {
}
