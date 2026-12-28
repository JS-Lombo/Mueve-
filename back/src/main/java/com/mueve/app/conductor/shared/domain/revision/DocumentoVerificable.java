package com.mueve.app.conductor.shared.domain.revision;

import java.time.LocalDate;

/**
 * Documento que una persona presenta y un revisor comprueba.
 */
public interface DocumentoVerificable {

    /** Cómo se nombra en los mensajes, con artículo: {@code "la licencia de conducir"}. */
    String nombre();

    /** Si vale ese día. Un documento que no vence vale siempre. */
    boolean estaVigenteEn(LocalDate fecha);
}
