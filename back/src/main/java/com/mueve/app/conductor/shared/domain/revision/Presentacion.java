package com.mueve.app.conductor.shared.domain.revision;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import lombok.EqualsAndHashCode;

import java.time.Instant;
import java.util.Optional;

import static com.mueve.app.shared.domain.vo.Valores.requerido;

/**
 * Un documento tal como se presentó y el resultado de su revisión: quién lo revisó, cuándo y, si lo rechazó, por
 * qué. Inmutable: revisarla devuelve otra presentación.
 */
@EqualsAndHashCode
public final class Presentacion<T extends DocumentoVerificable> {

    private final PresentacionId id;
    private final T documento;
    private final Instant presentadoEn;
    private final EstadoDeRevision estado;
    private final UsuarioId revisadoPor;
    private final Instant revisadoEn;
    private final MotivoDeRechazoVO motivoDeRechazo;

    private Presentacion(PresentacionId id, T documento, Instant presentadoEn, EstadoDeRevision estado,
                         UsuarioId revisadoPor, Instant revisadoEn, MotivoDeRechazoVO motivoDeRechazo) {
        this.id = requerido("presentacionId", id);
        this.documento = requerido("documento", documento);
        this.presentadoEn = requerido("presentadoEn", presentadoEn);
        this.estado = requerido("estadoDeRevision", estado);
        boolean revisada = estado != EstadoDeRevision.PENDIENTE;
        if (revisada != (revisadoPor != null) || revisada != (revisadoEn != null)) {
            throw new ValorInvalidoException("revisadoPor", "es obligatorio solo cuando el documento ya fue revisado");
        }
        if ((estado == EstadoDeRevision.RECHAZADO) != (motivoDeRechazo != null)) {
            throw new ValorInvalidoException("motivoDeRechazo", "es obligatorio solo cuando el documento fue rechazado");
        }
        this.revisadoPor = revisadoPor;
        this.revisadoEn = revisadoEn;
        this.motivoDeRechazo = motivoDeRechazo;
    }

    static <T extends DocumentoVerificable> Presentacion<T> nueva(T documento, Instant ahora) {
        return new Presentacion<>(PresentacionId.nuevo(), documento, ahora, EstadoDeRevision.PENDIENTE, null, null, null);
    }

    /** Reconstruye una presentación existente (desde persistencia). */
    public static <T extends DocumentoVerificable> Presentacion<T> reconstituir(
            PresentacionId id, T documento, Instant presentadoEn, EstadoDeRevision estado, UsuarioId revisadoPor,
            Instant revisadoEn, MotivoDeRechazoVO motivoDeRechazo) {
        return new Presentacion<>(id, documento, presentadoEn, estado, revisadoPor, revisadoEn, motivoDeRechazo);
    }

    Presentacion<T> aprobadaPor(UsuarioId revisor, Instant ahora) {
        return new Presentacion<>(id, documento, presentadoEn, EstadoDeRevision.APROBADO, requerido("revisor", revisor),
                ahora, null);
    }

    Presentacion<T> rechazadaPor(UsuarioId revisor, MotivoDeRechazoVO motivo, Instant ahora) {
        return new Presentacion<>(id, documento, presentadoEn, EstadoDeRevision.RECHAZADO, requerido("revisor", revisor),
                ahora, requerido("motivoDeRechazo", motivo));
    }

    public PresentacionId getId() {
        return id;
    }

    public T getDocumento() {
        return documento;
    }

    public Instant getPresentadoEn() {
        return presentadoEn;
    }

    public EstadoDeRevision getEstado() {
        return estado;
    }

    public Optional<UsuarioId> getRevisadoPor() {
        return Optional.ofNullable(revisadoPor);
    }

    public Optional<Instant> getRevisadoEn() {
        return Optional.ofNullable(revisadoEn);
    }

    public Optional<MotivoDeRechazoVO> getMotivoDeRechazo() {
        return Optional.ofNullable(motivoDeRechazo);
    }
}
