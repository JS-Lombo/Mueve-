package com.mueve.app.autenticacion.sesion.command.shared.infrastructure.persistence;

import com.mueve.app.shared.infrastructure.persistence.escritura.EntidadEscrituraBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * Entidad JPA (lado de escritura) de la sesión de una persona. Solo representa la fila de
 * {@code autenticacion.sesion}: la rotación y el cierre pertenecen al modelo de dominio {@code Sesion}.
 */
@Getter
@Entity
@Table(name = "sesion", schema = "autenticacion")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SesionEntity extends EntidadEscrituraBase {

    @Column(name = "usuario_id", nullable = false, updatable = false)
    private UUID usuarioId;

    @Column(name = "hash_token_vigente", nullable = false, length = 64)
    private String hashTokenVigente;

    @Column(name = "iniciada_en", nullable = false, updatable = false)
    private Instant iniciadaEn;

    @Column(name = "renovada_en", nullable = false)
    private Instant renovadaEn;

    @Column(name = "vence_en", nullable = false)
    private Instant venceEn;

    @Column(name = "cerrada_en")
    private Instant cerradaEn;

    @Column(name = "motivo_de_cierre", length = 30)
    private String motivoDeCierre;

    SesionEntity(UUID id, Long version, UUID usuarioId, String hashTokenVigente, Instant iniciadaEn,
                 Instant renovadaEn, Instant venceEn, Instant cerradaEn, String motivoDeCierre) {
        super(id, version);
        this.usuarioId = usuarioId;
        this.hashTokenVigente = hashTokenVigente;
        this.iniciadaEn = iniciadaEn;
        this.renovadaEn = renovadaEn;
        this.venceEn = venceEn;
        this.cerradaEn = cerradaEn;
        this.motivoDeCierre = motivoDeCierre;
    }
}
