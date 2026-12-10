package com.mueve.app.autorizacion.usuariosistema.command.shared.infrastructure.persistence;

import com.mueve.app.shared.infrastructure.persistence.escritura.EntidadEscrituraBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Entidad JPA (lado de escritura) de la cuenta de un usuario dentro de la aplicación.
 *
 * <p>Solo representa la fila de la tabla {@code autorizacion.usuario_sistema}; el comportamiento
 * (máquina de estados) pertenece al modelo de dominio {@code UsuarioSistema}.
 */
@Getter
@Entity
@Table(name = "usuario_sistema", schema = "autorizacion")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UsuarioSistemaEntity extends EntidadEscrituraBase {

    /** Referencia por identidad a {@code autenticacion.usuario}; única (relación uno a uno). */
    @Column(name = "usuario_id", nullable = false, unique = true, updatable = false)
    private UUID usuarioId;

    @Column(name = "estado", nullable = false, length = 20)
    private String estado;

    @Column(name = "motivo_bloqueo", length = 255)
    private String motivoBloqueo;

    public UsuarioSistemaEntity(UUID id, Long version, UUID usuarioId, String estado, String motivoBloqueo) {
        super(id, version);
        this.usuarioId = usuarioId;
        this.estado = estado;
        this.motivoBloqueo = motivoBloqueo;
    }
}
