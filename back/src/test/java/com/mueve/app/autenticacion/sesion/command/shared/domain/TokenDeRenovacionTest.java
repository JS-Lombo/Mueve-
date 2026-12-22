package com.mueve.app.autenticacion.sesion.command.shared.domain;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class TokenDeRenovacionTest {

    @Test
    void elValorIncluyeLaSesionYUnSecretoAleatorio() {
        SesionId sesionId = SesionId.nuevo();

        TokenDeRenovacion token = TokenDeRenovacion.generarPara(sesionId);

        assertThat(token.sesionId()).isEqualTo(sesionId);
        assertThat(token.valor()).matches(sesionId.valor() + "\\.[A-Za-z0-9_-]{43}");
    }

    @Test
    void cadaTokenEsDistinto() {
        SesionId sesionId = SesionId.nuevo();
        Set<String> valores = new HashSet<>();

        for (int i = 0; i < 1_000; i++) {
            valores.add(TokenDeRenovacion.generarPara(sesionId).valor());
        }

        assertThat(valores).hasSize(1_000);
    }

    @Test
    void leerDevuelveElMismoTokenYElMismoHash() {
        TokenDeRenovacion original = TokenDeRenovacion.generarPara(SesionId.nuevo());

        TokenDeRenovacion leido = TokenDeRenovacion.leer(original.valor()).orElseThrow();

        assertThat(leido.sesionId()).isEqualTo(original.sesionId());
        assertThat(leido.valor()).isEqualTo(original.valor());
        assertThat(leido.hash()).isEqualTo(original.hash());
    }

    @Test
    void elHashEsUnSha256DelSecretoYCambiaConCadaToken() {
        SesionId sesionId = SesionId.nuevo();

        TokenDeRenovacion uno = TokenDeRenovacion.generarPara(sesionId);
        TokenDeRenovacion otro = TokenDeRenovacion.generarPara(sesionId);

        assertThat(uno.hash().getValor()).hasSize(64).doesNotContain(uno.valor().substring(37));
        assertThat(uno.hash()).isNotEqualTo(otro.hash());
    }

    @Test
    void noLeeValoresConOtroFormato() {
        String sesion = SesionId.nuevo().toString();

        assertThat(TokenDeRenovacion.leer(null)).isEmpty();
        assertThat(TokenDeRenovacion.leer("")).isEmpty();
        assertThat(TokenDeRenovacion.leer("sin-separador")).isEmpty();
        assertThat(TokenDeRenovacion.leer("no-es-uuid." + "a".repeat(43))).isEmpty();
        assertThat(TokenDeRenovacion.leer(sesion + ".corto")).isEmpty();
        assertThat(TokenDeRenovacion.leer(sesion + "." + "a".repeat(42) + "=")).isEmpty();
        assertThat(TokenDeRenovacion.leer(sesion + "." + "a".repeat(44))).isEmpty();
    }

    @Test
    void elTextoNoMuestraElSecreto() {
        TokenDeRenovacion token = TokenDeRenovacion.generarPara(SesionId.nuevo());

        assertThat(token.toString()).doesNotContain(token.valor().substring(37));
    }
}
