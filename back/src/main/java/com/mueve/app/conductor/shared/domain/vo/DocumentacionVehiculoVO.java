package com.mueve.app.conductor.shared.domain.vo;

import com.mueve.app.conductor.shared.domain.exception.RenovacionDeDocumentoInvalidaException;
import com.mueve.app.shared.domain.vo.Valores;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * Documentación obligatoria de un vehículo en Argentina para circular y hacer envíos: seguro obligatorio,
 * revisión técnica (VTV o RTO) y cédula de identificación del vehículo.
 * Inmutable: renovar un documento devuelve una nueva documentación.
 */
@EqualsAndHashCode
public final class DocumentacionVehiculoVO {

    private final SeguroObligatorioVO seguro;
    private final RevisionTecnicaVO revisionTecnica;
    private final CedulaVehiculoVO cedula;

    private DocumentacionVehiculoVO(SeguroObligatorioVO seguro, RevisionTecnicaVO revisionTecnica,
                                    CedulaVehiculoVO cedula) {
        this.seguro = Valores.requerido("seguro", seguro);
        this.revisionTecnica = Valores.requerido("revisionTecnica", revisionTecnica);
        this.cedula = Valores.requerido("cedula", cedula);
    }

    public static DocumentacionVehiculoVO of(SeguroObligatorioVO seguro, RevisionTecnicaVO revisionTecnica,
                                             CedulaVehiculoVO cedula) {
        return new DocumentacionVehiculoVO(seguro, revisionTecnica, cedula);
    }

    /** Seguro y revisión técnica vigentes ese día (la cédula no vence). */
    public boolean estaAlDiaEn(LocalDate fecha) {
        Valores.requerido("fecha", fecha);
        return seguro.estaVigenteEn(fecha) && revisionTecnica.estaVigenteEn(fecha);
    }

    /** Reemplaza el seguro por una póliza que vence después de la actual (puede ser de otra aseguradora). */
    public DocumentacionVehiculoVO conSeguroRenovado(SeguroObligatorioVO nuevoSeguro) {
        Valores.requerido("seguro", nuevoSeguro);
        if (!nuevoSeguro.getFechaVencimiento().isAfter(seguro.getFechaVencimiento())) {
            throw new RenovacionDeDocumentoInvalidaException("el seguro obligatorio");
        }
        return new DocumentacionVehiculoVO(nuevoSeguro, revisionTecnica, cedula);
    }

    /** Registra una nueva revisión técnica que vence después de la actual. */
    public DocumentacionVehiculoVO conRevisionTecnicaRenovada(RevisionTecnicaVO nuevaRevision) {
        Valores.requerido("revisionTecnica", nuevaRevision);
        if (!nuevaRevision.getFechaVencimiento().isAfter(revisionTecnica.getFechaVencimiento())) {
            throw new RenovacionDeDocumentoInvalidaException("la revisión técnica (" + nuevaRevision.getTipo() + ")");
        }
        return new DocumentacionVehiculoVO(seguro, nuevaRevision, cedula);
    }

    /** Reemplaza la cédula (por ejemplo, al pasar de autorizado a titular). */
    public DocumentacionVehiculoVO conCedula(CedulaVehiculoVO nuevaCedula) {
        return new DocumentacionVehiculoVO(seguro, revisionTecnica, Valores.requerido("cedula", nuevaCedula));
    }

    public SeguroObligatorioVO getSeguro() {
        return seguro;
    }

    public RevisionTecnicaVO getRevisionTecnica() {
        return revisionTecnica;
    }

    public CedulaVehiculoVO getCedula() {
        return cedula;
    }
}
