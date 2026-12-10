package com.mueve.app.shared.domain.evento;

import java.time.Instant;

/**
 * Algo relevante que ocurrió en el dominio. Los agregados los registran y, más adelante,
 * se publicarán (outbox) para alimentar la base de lectura y a otros bounded contexts.
 */
public interface EventoDeDominio {

    Instant ocurridoEn();
}
