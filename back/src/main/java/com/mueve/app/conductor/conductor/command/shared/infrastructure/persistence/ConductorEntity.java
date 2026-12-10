package com.mueve.app.conductor.conductor.command.shared.infrastructure.persistence;

import com.mueve.app.shared.infrastructure.persistence.escritura.EntidadEscrituraBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Entidad JPA (lado de escritura) de un conductor: fila de {@code conductor.conductor}.
 * El comportamiento pertenece al modelo de dominio {@code Conductor}.
 */
@Getter
@Entity
@Table(name = "conductor", schema = "conductor")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ConductorEntity extends EntidadEscrituraBase {

    /** Referencia por identidad a {@code autenticacion.usuario}; única (relación uno a uno). */
    @Column(name = "usuario_id", nullable = false, unique = true, updatable = false)
    private UUID usuarioId;

    @Column(name = "estado", nullable = false, length = 30)
    private String estado;

    @Column(name = "motivo_suspension", length = 255)
    private String motivoSuspension;

    @Column(name = "numero_licencia", nullable = false, length = 20)
    private String numeroLicencia;

    /** Categorías separadas por coma, p. ej. {@code "A2,B1"}. */
    @Column(name = "categorias_licencia", nullable = false, length = 40)
    private String categoriasLicencia;

    @Column(name = "vencimiento_licencia", nullable = false)
    private LocalDate vencimientoLicencia;

    @SuppressWarnings("java:S107")
    public ConductorEntity(UUID id, Long version, UUID usuarioId, String estado, String motivoSuspension,
                           String numeroLicencia, String categoriasLicencia, LocalDate vencimientoLicencia) {
        super(id, version);
        this.usuarioId = usuarioId;
        this.estado = estado;
        this.motivoSuspension = motivoSuspension;
        this.numeroLicencia = numeroLicencia;
        this.categoriasLicencia = categoriasLicencia;
        this.vencimientoLicencia = vencimientoLicencia;
    }
}
