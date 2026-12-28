package com.mueve.app.conductor.conductor.command.shared.domain.verificacion;

/**
 * Lo que concluyó un {@link VerificadorDeDocumentos}.
 */
public enum ResultadoDeVerificacion {
    /** Comprobó todo lo que comprobaría una persona: es real, coincide con los datos y es de esa persona. */
    VALIDO,
    /** Encontró algo mal. Decide una persona, por si la que falla es la fuente consultada. */
    INVALIDO,
    /** No alcanza para decidir: decide una persona. */
    NO_DETERMINADO
}
