package com.mueve.app.autorizacion.rol.command.shared.domain.evento;

import com.mueve.app.autorizacion.shared.domain.Permiso;
import com.mueve.app.shared.domain.evento.EventoDeDominio;

import java.time.Instant;
import java.util.UUID;

/**
 * Un rol perdió un permiso: las cuentas con ese rol lo pierden, salvo que otro de sus roles lo tenga.
 */
public record PermisoQuitadoDeRol(UUID rolId, Permiso permiso, Instant ocurridoEn) implements EventoDeDominio {
}
