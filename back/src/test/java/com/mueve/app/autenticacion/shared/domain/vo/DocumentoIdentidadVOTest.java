package com.mueve.app.autenticacion.shared.domain.vo;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DocumentoIdentidadVOTest {

    @ParameterizedTest
    @CsvSource({
            "30.111.222, 30111222",
            "30 111 222, 30111222",
            "7.123.456, 7123456",
            "07.123.456, 7123456"
    })
    void normalizaElDni(String entrada, String esperado) {
        DocumentoIdentidadVO documento = DocumentoIdentidadVO.of(TipoDocumento.DNI, entrada);

        assertThat(documento.getTipo()).isEqualTo(TipoDocumento.DNI);
        assertThat(documento.getNumero()).isEqualTo(esperado);
    }

    @ParameterizedTest
    @ValueSource(strings = {"712345", "123456789", "3011122A", "0000000"})
    void elDniTiene7u8Digitos(String numero) {
        assertThatThrownBy(() -> DocumentoIdentidadVO.of(TipoDocumento.DNI, numero))
                .isInstanceOf(ValorInvalidoException.class)
                .hasMessage("numeroDocumento: el DNI debe tener 7 u 8 dígitos");
    }

    @Test
    void normalizaElPasaporte() {
        assertThat(DocumentoIdentidadVO.of(TipoDocumento.PASAPORTE, "aab-123456").getNumero()).isEqualTo("AAB123456");
    }

    @ParameterizedTest
    @ValueSource(strings = {"AB123", "AB#12345", "ÑANDU123"})
    void elPasaporteTieneEntre6y20LetrasODigitos(String numero) {
        assertThatThrownBy(() -> DocumentoIdentidadVO.of(TipoDocumento.PASAPORTE, numero))
                .isInstanceOf(ValorInvalidoException.class)
                .extracting("campo").isEqualTo("numeroDocumento");
        assertThatThrownBy(() -> DocumentoIdentidadVO.of(TipoDocumento.PASAPORTE, "A".repeat(21)))
                .isInstanceOf(ValorInvalidoException.class);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = " ")
    void elNumeroEsObligatorio(String numero) {
        assertThatThrownBy(() -> DocumentoIdentidadVO.of(TipoDocumento.DNI, numero))
                .isInstanceOf(ValorInvalidoException.class)
                .hasMessage("numeroDocumento: es obligatorio");
    }

    @Test
    void elTipoEsObligatorio() {
        assertThatThrownBy(() -> DocumentoIdentidadVO.of(null, "30111222"))
                .isInstanceOf(ValorInvalidoException.class)
                .extracting("campo").isEqualTo("tipoDocumento");
    }

    @Test
    void elMismoNumeroConOtroTipoEsOtroDocumento() {
        assertThat(DocumentoIdentidadVO.of(TipoDocumento.DNI, "30111222"))
                .isEqualTo(DocumentoIdentidadVO.of(TipoDocumento.DNI, "30.111.222"))
                .isNotEqualTo(DocumentoIdentidadVO.of(TipoDocumento.PASAPORTE, "30111222"));
    }
}
