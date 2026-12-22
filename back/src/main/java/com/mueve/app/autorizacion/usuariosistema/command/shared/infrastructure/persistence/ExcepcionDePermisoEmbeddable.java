package com.mueve.app.autorizacion.usuariosistema.command.shared.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Fila de {@code autorizacion.usuario_sistema_excepcion_permiso}: un permiso concedido o revocado a una cuenta
 * por fuera de sus roles. Sin lógica: las reglas están en el modelo {@code ExcepcionDePermiso}.
 */
@Getter
@Embeddable
@EqualsAndHashCode
@NoArgsConstructor(access = AccessLevel.PROTECTED)
class ExcepcionDePermisoEmbeddable {

    @Column(name = "permiso", nullable = false, length = 50)
    private String permiso;

    @Column(name = "tipo", nullable = false, length = 10)
    private String tipo;

    @Column(name = "motivo", nullable = false, length = 255)
    private String motivo;

    ExcepcionDePermisoEmbeddable(String permiso, String tipo, String motivo) {
        this.permiso = permiso;
        this.tipo = tipo;
        this.motivo = motivo;
    }
}
