package com.mueve.app.conductor.shared.domain.vo;

import com.mueve.app.shared.domain.vo.Valores;
import lombok.EqualsAndHashCode;

/**
 * Los documentos que se presentan juntos al registrar un vehículo en Argentina: seguro obligatorio, revisión técnica
 * (VTV o RTO) y cédula de identificación. Después cada uno se revisa y se renueva por separado.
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
