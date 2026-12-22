package com.mueve.app.autenticacion.shared.domain.vo;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class HashTokenDeRenovacionVOTest {

    private static final String SHA256 = "a".repeat(64);

    @Test
    void aceptaUnSha256EnHexadecimal() {
        assertThat(HashTokenDeRenovacionVO.of(SHA256).getValor()).isEqualTo(SHA256);
        assertThat(HashTokenDeRenovacionVO.of(SHA256)).isEqualTo(HashTokenDeRenovacionVO.of(SHA256));
    }

    @Test
    void rechazaCualquierOtraCosa() {
        assertThatThrownBy(() -> HashTokenDeRenovacionVO.of(null)).isInstanceOf(ValorInvalidoException.class);
        assertThatThrownBy(() -> HashTokenDeRenovacionVO.of("a".repeat(63))).isInstanceOf(ValorInvalidoException.class);
        assertThatThrownBy(() -> HashTokenDeRenovacionVO.of("A".repeat(64))).isInstanceOf(ValorInvalidoException.class);
        assertThatThrownBy(() -> HashTokenDeRenovacionVO.of("g".repeat(64))).isInstanceOf(ValorInvalidoException.class);
    }

    @Test
    void noSeMuestraCompleto() {
        assertThat(HashTokenDeRenovacionVO.of(SHA256).toString()).isEqualTo("aaaaaaaa…");
    }
}
