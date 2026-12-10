package com.mueve.app.shared.domain.modelo;

import com.mueve.app.shared.domain.evento.EventoDeDominio;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Base de toda raíz de agregado: acumula los eventos de dominio que produce su comportamiento
 * y conserva la versión de concurrencia optimista con la que se cargó.
 *
 * <p>{@code version} es {@code null} en un agregado recién creado que todavía no se ha guardado.
 */
public abstract class RaizDeAgregado {

    private final List<EventoDeDominio> eventos = new ArrayList<>();
    private final Long version;

    protected RaizDeAgregado(Long version) {
        this.version = version;
    }

    protected final void registrarEvento(EventoDeDominio evento) {
        eventos.add(Objects.requireNonNull(evento, "evento"));
    }

    /**
     * Devuelve los eventos pendientes y los elimina del agregado (se publican una sola vez).
     */
    public final List<EventoDeDominio> extraerEventos() {
        List<EventoDeDominio> pendientes = List.copyOf(eventos);
        eventos.clear();
        return pendientes;
    }

    public final Long getVersion() {
        return version;
    }

    public final boolean esNuevo() {
        return version == null;
    }
}
