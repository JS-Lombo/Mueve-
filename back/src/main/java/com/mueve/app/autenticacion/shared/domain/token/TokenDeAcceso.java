package com.mueve.app.autenticacion.shared.domain.token;

import com.mueve.app.shared.domain.vo.Valores;

import java.time.Instant;

/**
 * Token de acceso emitido para una persona: lo que la app envía en cada request ({@code Bearer}) y cuándo
 * vence. No se guarda en el servidor.
 */
public record TokenDeAcceso(String valor, Instant venceEn) {

    public TokenDeAcceso {
        Valores.requerido("valor", valor);
        Valores.requerido("venceEn", venceEn);
    }
}
