package com.mueve.app.conductor.shared.domain.vo;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CertificadoAntecedentesVOTest {

    private static final LocalDate HOY = LocalDate.of(2026, 12, 16);
    private static final Clock RELOJ = Clock.fixed(HOY.atStartOfDay(ZoneId.systemDefault()).toInstant(), ZoneId.systemDefault());
    private static final LocalDate EMISION = LocalDate.of(2026, 3, 10);

    @Test
    void normalizaElNumero() {
        assertThat(CertificadoAntecedentesVO.of(" rnr-123 456 ", EMISION, false, RELOJ).getNumero()).isEqualTo("RNR-123456");
    }

    @Test
    void esVigenteDuranteUnAnioDesdeSuEmision() {
        CertificadoAntecedentesVO certificado = CertificadoAntecedentesVO.of("RNR-123456", EMISION, false, RELOJ);

        assertThat(certificado.getFechaVencimiento()).isEqualTo(LocalDate.of(2027, 3, 10));
        assertThat(certificado.estaVigenteEn(EMISION)).isTrue();
        assertThat(certificado.estaVigenteEn(LocalDate.of(2027, 3, 10))).isTrue();
        assertThat(certificado.estaVigenteEn(LocalDate.of(2027, 3, 11))).isFalse();
        assertThat(certificado.estaVigenteEn(EMISION.minusDays(1))).isFalse();
    }

    @Test
    void indicaSiRegistraAntecedentes() {
        assertThat(CertificadoAntecedentesVO.of("RNR-1", EMISION, true, RELOJ).registraAntecedentes()).isTrue();
        assertThat(CertificadoAntecedentesVO.of("RNR-2", EMISION, false, RELOJ).registraAntecedentes()).isFalse();
    }

    @Test
    void laFechaDeEmisionNoPuedeSerFutura() {
        assertThatThrownBy(() -> CertificadoAntecedentesVO.of("RNR-123456", HOY.plusDays(1), false, RELOJ))
                .isInstanceOf(ValorInvalidoException.class)
                .extracting("campo").isEqualTo("emisionCertificadoAntecedentes");
    }

    @Test
    void validaElNumeroYLaFecha() {
        assertThatThrownBy(() -> CertificadoAntecedentesVO.of("", EMISION, false, RELOJ))
                .isInstanceOf(ValorInvalidoException.class);
        assertThatThrownBy(() -> CertificadoAntecedentesVO.of("AB", EMISION, false, RELOJ))
                .isInstanceOf(ValorInvalidoException.class);
        assertThatThrownBy(() -> CertificadoAntecedentesVO.of("RNR-123456", null, false, RELOJ))
                .isInstanceOf(ValorInvalidoException.class);
    }
}
