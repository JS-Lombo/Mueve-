package com.mueve.app.conductor.shared.domain.revision;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import com.mueve.app.shared.domain.vo.Valores;
import lombok.EqualsAndHashCode;

import java.util.Optional;

/**
 * Quién aprobó o rechazó un documento: una persona de Mueve o el sistema, con el verificador automático que lo
 * comprobó (por ejemplo {@code RENAPER}). Siempre uno de los dos.
 */
@EqualsAndHashCode
public final class Revisor {

    public static final int MIN_VERIFICADOR = 2;
    public static final int MAX_VERIFICADOR = 40;

    private final UsuarioId persona;
    private final String verificador;

    private Revisor(UsuarioId persona, String verificador) {
        if ((persona == null) == (verificador == null)) {
            throw new ValorInvalidoException("revisor", "debe ser una persona o el sistema");
        }
        this.persona = persona;
        this.verificador = verificador == null ? null
                : Valores.texto("verificador", verificador, MIN_VERIFICADOR, MAX_VERIFICADOR);
    }

    public static Revisor persona(UsuarioId persona) {
        return new Revisor(Valores.requerido("revisor", persona), null);
    }

    /** El sistema, con el resultado de ese verificador automático. */
    public static Revisor sistema(String verificador) {
        return new Revisor(null, Valores.requerido("verificador", verificador));
    }

    /** Reconstruye un revisor existente (desde persistencia): viene uno de los dos datos. */
    public static Revisor reconstituir(UsuarioId persona, String verificador) {
        return new Revisor(persona, verificador);
    }

    /** Si es esa persona. El sistema no es ninguna. */
    public boolean es(UsuarioId usuarioId) {
        return persona != null && persona.equals(usuarioId);
    }

    /** Vacío si lo revisó el sistema. */
    public Optional<UsuarioId> getPersona() {
        return Optional.ofNullable(persona);
    }

    /** Vacío si lo revisó una persona. */
    public Optional<String> getVerificador() {
        return Optional.ofNullable(verificador);
    }
}
