package com.mueve.app.conductor.shared.domain.vo;

import com.mueve.app.conductor.shared.domain.exception.RenovacionDeDocumentoInvalidaException;
import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DocumentacionVehiculoVOTest {

    private static final LocalDate VENCE_SEGURO = LocalDate.of(2027, 3, 31);
    private static final LocalDate VENCE_VTV = LocalDate.of(2027, 8, 15);

    private static DocumentacionVehiculoVO unaDocumentacion() {
        return DocumentacionVehiculoVO.of(
                SeguroObligatorioVO.of("La Segunda", "pol-123 456", VENCE_SEGURO),
                RevisionTecnicaVO.of(TipoRevisionTecnica.VTV, VENCE_VTV),
                CedulaVehiculoVO.deTitular("ab 123 456"));
    }

    @Test
    void normalizaLosNumerosDePolizaYCedula() {
        DocumentacionVehiculoVO documentacion = unaDocumentacion();

        assertThat(documentacion.getSeguro().getNumeroPoliza()).isEqualTo("POL-123456");
        assertThat(documentacion.getCedula().getNumero()).isEqualTo("AB123456");
        assertThat(documentacion.getCedula().conductorEsTitular()).isTrue();
        assertThat(CedulaVehiculoVO.deAutorizado("AB123456").conductorEsTitular()).isFalse();
    }

    @Test
    void estaAlDiaMientrasSeguroYRevisionEstenVigentes() {
        DocumentacionVehiculoVO documentacion = unaDocumentacion();

        assertThat(documentacion.estaAlDiaEn(VENCE_SEGURO)).isTrue();
        assertThat(documentacion.estaAlDiaEn(VENCE_SEGURO.plusDays(1))).isFalse();

        DocumentacionVehiculoVO conSeguroNuevo = documentacion.conSeguroRenovado(
                SeguroObligatorioVO.of("Sancor", "POL-999", LocalDate.of(2028, 3, 31)));
        assertThat(conSeguroNuevo.estaAlDiaEn(VENCE_VTV)).isTrue();
        assertThat(conSeguroNuevo.estaAlDiaEn(VENCE_VTV.plusDays(1))).isFalse();
    }

    @Test
    void renovarDevuelveUnaDocumentacionNuevaSinModificarLaOriginal() {
        DocumentacionVehiculoVO original = unaDocumentacion();

        DocumentacionVehiculoVO renovada = original.conRevisionTecnicaRenovada(
                RevisionTecnicaVO.of(TipoRevisionTecnica.RTO, LocalDate.of(2028, 8, 15)));

        assertThat(original.getRevisionTecnica().getTipo()).isEqualTo(TipoRevisionTecnica.VTV);
        assertThat(renovada.getRevisionTecnica().getTipo()).isEqualTo(TipoRevisionTecnica.RTO);
        assertThat(renovada.getSeguro()).isEqualTo(original.getSeguro());
    }

    @Test
    void lasRenovacionesDebenVencerDespuesDeLasActuales() {
        DocumentacionVehiculoVO documentacion = unaDocumentacion();

        assertThatThrownBy(() -> documentacion.conSeguroRenovado(SeguroObligatorioVO.of("Sancor", "POL-1", VENCE_SEGURO)))
                .isInstanceOf(RenovacionDeDocumentoInvalidaException.class);
        assertThatThrownBy(() -> documentacion.conRevisionTecnicaRenovada(
                RevisionTecnicaVO.of(TipoRevisionTecnica.VTV, LocalDate.of(2020, 1, 1))))
                .isInstanceOf(RenovacionDeDocumentoInvalidaException.class);
    }

    @Test
    void validaCadaDocumento() {
        assertThatThrownBy(() -> SeguroObligatorioVO.of(" ", "POL-1", VENCE_SEGURO))
                .isInstanceOf(ValorInvalidoException.class).extracting("campo").isEqualTo("aseguradora");
        assertThatThrownBy(() -> SeguroObligatorioVO.of("La Segunda", "P", VENCE_SEGURO))
                .isInstanceOf(ValorInvalidoException.class).extracting("campo").isEqualTo("numeroPoliza");
        assertThatThrownBy(() -> SeguroObligatorioVO.of("La Segunda", "POL-1", null))
                .isInstanceOf(ValorInvalidoException.class).extracting("campo").isEqualTo("vencimientoSeguro");
        assertThatThrownBy(() -> RevisionTecnicaVO.of(null, VENCE_VTV))
                .isInstanceOf(ValorInvalidoException.class).extracting("campo").isEqualTo("tipoRevisionTecnica");
        assertThatThrownBy(() -> CedulaVehiculoVO.deTitular("12AB"))
                .isInstanceOf(ValorInvalidoException.class).extracting("campo").isEqualTo("numeroCedula");
        assertThatThrownBy(() -> DocumentacionVehiculoVO.of(null, RevisionTecnicaVO.of(TipoRevisionTecnica.VTV, VENCE_VTV),
                CedulaVehiculoVO.deTitular("AB123456")))
                .isInstanceOf(ValorInvalidoException.class).extracting("campo").isEqualTo("seguro");
    }
}
