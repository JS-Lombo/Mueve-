package com.mueve.app.conductor.shared.domain.revision;

import com.mueve.app.shared.domain.vo.Valores;

import java.util.UUID;

/**
 * Identifica una presentación concreta de un documento. El revisor aprueba o rechaza <b>esa</b> presentación: si
 * mientras tanto la persona presentó otra, la revisión no se aplica al documento nuevo.
 */
public record PresentacionId(UUID valor) {

    public PresentacionId {
        Valores.requerido("presentacionId", valor);
    }

    public static PresentacionId nuevo() {
        return new PresentacionId(UUID.randomUUID());
    }

    public static PresentacionId of(UUID valor) {
        return new PresentacionId(valor);
    }

    @Override
    public String toString() {
        return valor.toString();
    }
}
