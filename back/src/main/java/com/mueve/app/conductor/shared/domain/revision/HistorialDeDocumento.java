package com.mueve.app.conductor.shared.domain.revision;

import com.mueve.app.conductor.shared.domain.exception.DocumentoSinRevisionPendienteException;
import com.mueve.app.conductor.shared.domain.exception.DocumentoVencidoException;
import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import lombok.EqualsAndHashCode;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static com.mueve.app.shared.domain.vo.Valores.requerido;

/**
 * Todas las presentaciones de un mismo documento, de la más vieja a la más nueva. Inmutable.
 *
 * <ul>
 *   <li>Vale el último documento <b>aprobado</b>. Al renovarlo sigue valiendo hasta que se apruebe el nuevo.</li>
 *   <li>Un rechazo grave ({@link CausaDeRechazo#esGrave()}) deja sin efecto lo aprobado antes, hasta que se
 *       apruebe otra presentación.</li>
 *   <li>Solo la última puede estar pendiente. Presentar otra antes de la revisión la reemplaza.</li>
 *   <li>No se presenta ni se aprueba un documento vencido.</li>
 * </ul>
 */
@EqualsAndHashCode
public final class HistorialDeDocumento<T extends DocumentoVerificable> {

    private final List<Presentacion<T>> presentaciones;

    private HistorialDeDocumento(List<Presentacion<T>> presentaciones) {
        if (presentaciones == null || presentaciones.isEmpty()) {
            throw new ValorInvalidoException("documento", "es obligatorio");
        }
        this.presentaciones = List.copyOf(presentaciones);
    }

    /** Historial de un documento que se presenta por primera vez. */
    public static <T extends DocumentoVerificable> HistorialDeDocumento<T> iniciarCon(T documento, Clock reloj) {
        requerido("documento", documento);
        exigirVigente(documento, reloj);
        return new HistorialDeDocumento<>(List.of(Presentacion.nueva(documento, reloj.instant())));
    }

    /** Reconstruye un historial existente (desde persistencia), de la más vieja a la más nueva. */
    public static <T extends DocumentoVerificable> HistorialDeDocumento<T> reconstituir(
            List<Presentacion<T>> presentaciones) {
        return new HistorialDeDocumento<>(presentaciones);
    }

    public HistorialDeDocumento<T> presentar(T documento, Clock reloj) {
        requerido("documento", documento);
        exigirVigente(documento, reloj);
        List<Presentacion<T>> nuevas = new ArrayList<>(presentaciones);
        if (estaPendiente()) {
            nuevas.removeLast();
        }
        nuevas.add(Presentacion.nueva(documento, reloj.instant()));
        return new HistorialDeDocumento<>(nuevas);
    }

    public HistorialDeDocumento<T> aprobar(PresentacionId id, UsuarioId revisor, Clock reloj) {
        Presentacion<T> pendiente = pendienteConId(id);
        exigirVigente(pendiente.getDocumento(), reloj);
        return conUltima(pendiente.aprobadaPor(revisor, reloj.instant()));
    }

    public HistorialDeDocumento<T> rechazar(PresentacionId id, UsuarioId revisor, MotivoDeRechazoVO motivo, Clock reloj) {
        return conUltima(pendienteConId(id).rechazadaPor(revisor, motivo, reloj.instant()));
    }

    /** El documento que vale hoy por hoy, sin mirar su vencimiento: el último aprobado, si no hay un rechazo grave después. */
    public Optional<T> aprobado() {
        for (Presentacion<T> presentacion : presentaciones.reversed()) {
            if (presentacion.getEstado() == EstadoDeRevision.APROBADO) {
                return Optional.of(presentacion.getDocumento());
            }
            if (presentacion.getMotivoDeRechazo().filter(motivo -> motivo.getCausa().esGrave()).isPresent()) {
                return Optional.empty();
            }
        }
        return Optional.empty();
    }

    /** Aprobado y vigente ese día. */
    public boolean estaAlDiaEn(LocalDate fecha) {
        requerido("fecha", fecha);
        return aprobado().filter(documento -> documento.estaVigenteEn(fecha)).isPresent();
    }

    /** Si fue rechazado por esa causa y desde entonces no se aprobó ninguna presentación. */
    public boolean tieneRechazoSinResolverPor(CausaDeRechazo causa) {
        for (Presentacion<T> presentacion : presentaciones.reversed()) {
            if (presentacion.getEstado() == EstadoDeRevision.APROBADO) {
                return false;
            }
            if (presentacion.getMotivoDeRechazo().filter(motivo -> motivo.getCausa() == causa).isPresent()) {
                return true;
            }
        }
        return false;
    }

    public boolean estaPendiente() {
        return ultima().getEstado() == EstadoDeRevision.PENDIENTE;
    }

    public Presentacion<T> ultima() {
        return presentaciones.getLast();
    }

    public List<Presentacion<T>> getPresentaciones() {
        return presentaciones;
    }

    private Presentacion<T> pendienteConId(PresentacionId id) {
        requerido("presentacionId", id);
        if (!estaPendiente() || !ultima().getId().equals(id)) {
            throw new DocumentoSinRevisionPendienteException(ultima().getDocumento().nombre());
        }
        return ultima();
    }

    private HistorialDeDocumento<T> conUltima(Presentacion<T> revisada) {
        List<Presentacion<T>> nuevas = new ArrayList<>(presentaciones);
        nuevas.set(nuevas.size() - 1, revisada);
        return new HistorialDeDocumento<>(nuevas);
    }

    private static void exigirVigente(DocumentoVerificable documento, Clock reloj) {
        if (!documento.estaVigenteEn(LocalDate.now(reloj))) {
            throw new DocumentoVencidoException(documento.nombre());
        }
    }
}
