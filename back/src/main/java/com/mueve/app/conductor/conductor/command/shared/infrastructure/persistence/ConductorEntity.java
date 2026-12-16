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

    @Column(name = "dni", nullable = false, unique = true, updatable = false, length = 8)
    private String dni;

    @Column(name = "cuil", nullable = false, unique = true, updatable = false, length = 11)
    private String cuil;

    @Column(name = "estado", nullable = false, length = 30)
    private String estado;

    @Column(name = "motivo_suspension", length = 255)
    private String motivoSuspension;

    @Column(name = "numero_licencia", nullable = false, length = 20)
    private String numeroLicencia;

    /** Nombres de {@code ClaseLicencia} separados por comas. */
    @Column(name = "clases_licencia", nullable = false, length = 100)
    private String clasesLicencia;

    @Column(name = "vencimiento_licencia", nullable = false)
    private LocalDate vencimientoLicencia;

    @Column(name = "numero_certificado_antecedentes", nullable = false, length = 30)
    private String numeroCertificadoAntecedentes;

    @Column(name = "emision_certificado_antecedentes", nullable = false)
    private LocalDate emisionCertificadoAntecedentes;

    @Column(name = "registra_antecedentes", nullable = false)
    private boolean registraAntecedentes;

    @SuppressWarnings("java:S107") // una fila con muchas columnas: la construye solo el mapper
    ConductorEntity(UUID id, Long version, UUID usuarioId, String dni, String cuil, String estado,
                    String motivoSuspension, String numeroLicencia, String clasesLicencia,
                    LocalDate vencimientoLicencia, String numeroCertificadoAntecedentes,
                    LocalDate emisionCertificadoAntecedentes, boolean registraAntecedentes) {
        super(id, version);
        this.usuarioId = usuarioId;
        this.dni = dni;
        this.cuil = cuil;
        this.estado = estado;
        this.motivoSuspension = motivoSuspension;
        this.numeroLicencia = numeroLicencia;
        this.clasesLicencia = clasesLicencia;
        this.vencimientoLicencia = vencimientoLicencia;
        this.numeroCertificadoAntecedentes = numeroCertificadoAntecedentes;
        this.emisionCertificadoAntecedentes = emisionCertificadoAntecedentes;
        this.registraAntecedentes = registraAntecedentes;
    }
}
