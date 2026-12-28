package com.mueve.app.conductor.vehiculo.command.shared.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Fila de {@code conductor.documento_vehiculo}: una presentación de un documento y su revisión. Según el tipo usa
 * unas columnas u otras (ver la migración). Sin lógica: las reglas están en {@code HistorialDeDocumento}.
 */
@Getter
@Embeddable
@EqualsAndHashCode
@NoArgsConstructor(access = AccessLevel.PROTECTED)
class DocumentoVehiculoEmbeddable {

    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "tipo", nullable = false, length = 20)
    private String tipo;

    /** Posición en el historial de ese tipo de documento, desde 0. */
    @Column(name = "orden", nullable = false)
    private int orden;

    /** Número de póliza o de cédula. */
    @Column(name = "numero", length = 30)
    private String numero;

    @Column(name = "aseguradora", length = 80)
    private String aseguradora;

    @Column(name = "tipo_revision_tecnica", length = 3)
    private String tipoRevisionTecnica;

    @Column(name = "conductor_es_titular")
    private Boolean conductorEsTitular;

    @Column(name = "fecha_vencimiento")
    private LocalDate fechaVencimiento;

    @Column(name = "presentado_en", nullable = false)
    private Instant presentadoEn;

    @Column(name = "estado", nullable = false, length = 20)
    private String estado;

    /** La persona que lo revisó. Vacío si lo revisó el sistema. */
    @Column(name = "revisado_por")
    private UUID revisadoPor;

    /** El verificador automático que lo revisó. Vacío si lo revisó una persona. */
    @Column(name = "verificado_por", length = 40)
    private String verificadoPor;

    @Column(name = "revisado_en")
    private Instant revisadoEn;

    @Column(name = "causa_rechazo", length = 30)
    private String causaRechazo;

    @Column(name = "detalle_rechazo", length = 255)
    private String detalleRechazo;

    @SuppressWarnings("java:S107") // una fila con muchas columnas: la construye solo el mapper
    DocumentoVehiculoEmbeddable(UUID id, String tipo, int orden, String numero, String aseguradora,
                                String tipoRevisionTecnica, Boolean conductorEsTitular,
                                LocalDate fechaVencimiento, Instant presentadoEn,
                                String estado, UUID revisadoPor, String verificadoPor, Instant revisadoEn,
                                String causaRechazo, String detalleRechazo) {
        this.id = id;
        this.tipo = tipo;
        this.orden = orden;
        this.numero = numero;
        this.aseguradora = aseguradora;
        this.tipoRevisionTecnica = tipoRevisionTecnica;
        this.conductorEsTitular = conductorEsTitular;
        this.fechaVencimiento = fechaVencimiento;
        this.presentadoEn = presentadoEn;
        this.estado = estado;
        this.revisadoPor = revisadoPor;
        this.verificadoPor = verificadoPor;
        this.revisadoEn = revisadoEn;
        this.causaRechazo = causaRechazo;
        this.detalleRechazo = detalleRechazo;
    }
}
