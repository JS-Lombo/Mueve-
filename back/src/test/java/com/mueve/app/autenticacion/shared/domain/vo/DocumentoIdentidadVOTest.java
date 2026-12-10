package com.mueve.app.autenticacion.shared.domain.vo;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DocumentoIdentidadVOTest {

    @Test
    void debeNormalizarElNumeroQuitandoPuntosYEspacios() {
        DocumentoIdentidadVO documento = DocumentoIdentidadVO.of(TipoDocumento.CEDULA_CIUDADANIA, " 1.020.304.050 ");

        assertThat(documento.getTipo()).isEqualTo(TipoDocumento.CEDULA_CIUDADANIA);
        assertThat(documento.getNumero()).isEqualTo("1020304050");
    }

    @Test
    void elPasaporteAdmiteLetrasYSeGuardaEnMayusculas() {
        assertThat(DocumentoIdentidadVO.of(TipoDocumento.PASAPORTE, "ab-123456").getNumero()).isEqualTo("AB123456");
    }

    @Test
    void laCedulaDeCiudadaniaSoloAdmiteDigitos() {
        assertThatThrownBy(() -> DocumentoIdentidadVO.of(TipoDocumento.CEDULA_CIUDADANIA, "AB123456"))
                .isInstanceOf(ValorInvalidoException.class)
                .hasMessageContaining("solo admite dígitos");
    }

    @Test
    void debeRechazarLongitudFueraDeRango() {
        assertThatThrownBy(() -> DocumentoIdentidadVO.of(TipoDocumento.PASAPORTE, "AB12"))
                .isInstanceOf(ValorInvalidoException.class);
        assertThatThrownBy(() -> DocumentoIdentidadVO.of(TipoDocumento.PASAPORTE, "A".repeat(21)))
                .isInstanceOf(ValorInvalidoException.class);
    }

    @Test
    void debeRechazarCaracteresEspeciales() {
        assertThatThrownBy(() -> DocumentoIdentidadVO.of(TipoDocumento.PASAPORTE, "AB#12345"))
                .isInstanceOf(ValorInvalidoException.class);
    }

    @Test
    void tipoYNumeroSonObligatorios() {
        assertThatThrownBy(() -> DocumentoIdentidadVO.of(null, "1020304050"))
                .isInstanceOf(ValorInvalidoException.class)
                .extracting("campo").isEqualTo("tipoDocumento");
        assertThatThrownBy(() -> DocumentoIdentidadVO.of(TipoDocumento.PASAPORTE, " "))
                .isInstanceOf(ValorInvalidoException.class)
                .extracting("campo").isEqualTo("numeroDocumento");
    }

    @Test
    void mismoNumeroConDistintoTipoSonDocumentosDistintos() {
        assertThat(DocumentoIdentidadVO.of(TipoDocumento.CEDULA_CIUDADANIA, "1020304050"))
                .isNotEqualTo(DocumentoIdentidadVO.of(TipoDocumento.TARJETA_IDENTIDAD, "1020304050"));
    }
}
