package com.mueve.app.shared.domain.evento;

/**
 * Puerto de salida: publica eventos para que otros bounded contexts reaccionen.
 *
 * <p>Los suscriptores se ejecutan dentro de la misma transacción de quien publica: si alguno falla, se
 * deshace todo (por ejemplo, no queda una persona registrada sin su cuenta).
 */
public interface PublicadorDeEventos {

    void publicar(EventoDeDominio evento);
}
