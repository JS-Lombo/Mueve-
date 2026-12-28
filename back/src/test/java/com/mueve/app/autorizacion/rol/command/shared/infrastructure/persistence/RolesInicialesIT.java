package com.mueve.app.autorizacion.rol.command.shared.infrastructure.persistence;

import com.mueve.app.autorizacion.rol.command.shared.domain.Rol;
import com.mueve.app.autorizacion.rol.command.shared.domain.RolRepositorio;
import com.mueve.app.autorizacion.shared.domain.vo.NombreRolVO;
import com.mueve.app.soporte.PruebaIntegracion;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static com.mueve.app.autorizacion.shared.domain.Permiso.CONDUCTOR_PRESENTAR_DOCUMENTOS;
import static com.mueve.app.autorizacion.shared.domain.Permiso.CONDUCTOR_REVISAR_DOCUMENTOS;
import static com.mueve.app.autorizacion.shared.domain.Permiso.ENVIO_ACTUALIZAR_ESTADO;
import static com.mueve.app.autorizacion.shared.domain.Permiso.ENVIO_CONSULTAR;
import static com.mueve.app.autorizacion.shared.domain.Permiso.ENVIO_CREAR;
import static com.mueve.app.autorizacion.shared.domain.Permiso.PAGO_CONSULTAR;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Los roles con los que se registran las personas los crea la migración V8 y se cargan como cualquier rol.
 */
class RolesInicialesIT extends PruebaIntegracion {

    @Autowired
    private RolRepositorio rolRepositorio;

    @Test
    void debeExistirElRolClienteConSusPermisos() {
        Rol cliente = rolRepositorio.buscarPorNombre(NombreRolVO.of("CLIENTE")).orElseThrow();

        assertThat(cliente.getPermisos()).containsExactlyInAnyOrder(ENVIO_CREAR, ENVIO_CONSULTAR, PAGO_CONSULTAR);
    }

    @Test
    void debeExistirElRolConductorConSusPermisos() {
        Rol conductor = rolRepositorio.buscarPorNombre(NombreRolVO.of("CONDUCTOR")).orElseThrow();

        assertThat(conductor.getPermisos()).containsExactlyInAnyOrder(CONDUCTOR_PRESENTAR_DOCUMENTOS, ENVIO_CONSULTAR,
                ENVIO_ACTUALIZAR_ESTADO);
    }

    @Test
    void debeExistirElRolRevisorConSuPermiso() {
        Rol revisor = rolRepositorio.buscarPorNombre(NombreRolVO.of("REVISOR")).orElseThrow();

        assertThat(revisor.getPermisos()).containsExactly(CONDUCTOR_REVISAR_DOCUMENTOS);
    }
}
