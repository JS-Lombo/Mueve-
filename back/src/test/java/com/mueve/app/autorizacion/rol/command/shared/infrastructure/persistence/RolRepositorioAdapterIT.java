package com.mueve.app.autorizacion.rol.command.shared.infrastructure.persistence;

import com.mueve.app.autorizacion.rol.command.shared.domain.Rol;
import com.mueve.app.autorizacion.rol.command.shared.domain.RolRepositorio;
import com.mueve.app.autorizacion.shared.domain.identificador.RolId;
import com.mueve.app.autorizacion.shared.domain.vo.DescripcionRolVO;
import com.mueve.app.autorizacion.shared.domain.vo.NombreRolVO;
import com.mueve.app.soporte.PruebaIntegracion;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static com.mueve.app.autorizacion.shared.domain.Permiso.ENVIO_CONSULTAR;
import static com.mueve.app.autorizacion.shared.domain.Permiso.ENVIO_CREAR;
import static com.mueve.app.autorizacion.shared.domain.Permiso.PAGO_CONSULTAR;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RolRepositorioAdapterIT extends PruebaIntegracion {

    private static final DescripcionRolVO DESCRIPCION = DescripcionRolVO.of("Rol de prueba de integración");

    @Autowired
    private RolRepositorio rolRepositorio;

    private static NombreRolVO nombreUnico() {
        return NombreRolVO.of("ROL_" + UUID.randomUUID().toString().substring(0, 8).replace('-', '_'));
    }

    @Test
    void debeGuardarYBuscarPorIdYPorNombreConSusPermisos() {
        NombreRolVO nombre = nombreUnico();
        Rol rol = Rol.crear(RolId.nuevo(), nombre, DESCRIPCION, Set.of(ENVIO_CREAR, ENVIO_CONSULTAR));

        rolRepositorio.guardar(rol);

        Rol porId = rolRepositorio.buscarPorId(rol.getId()).orElseThrow();
        assertThat(porId.getNombre()).isEqualTo(nombre);
        assertThat(porId.getPermisos()).containsExactlyInAnyOrder(ENVIO_CREAR, ENVIO_CONSULTAR);
        assertThat(rolRepositorio.buscarPorNombre(nombre)).isPresent();
        assertThat(rolRepositorio.existeConNombre(nombre)).isTrue();
        assertThat(rolRepositorio.existeConNombre(nombreUnico())).isFalse();
    }

    @Test
    void debePersistirLosPermisosAgregadosYQuitados() {
        Rol rol = Rol.crear(RolId.nuevo(), nombreUnico(), DESCRIPCION, Set.of(ENVIO_CREAR, ENVIO_CONSULTAR));
        rolRepositorio.guardar(rol);

        Rol cargado = rolRepositorio.buscarPorId(rol.getId()).orElseThrow();
        cargado.agregarPermiso(PAGO_CONSULTAR);
        cargado.quitarPermiso(ENVIO_CREAR);
        rolRepositorio.guardar(cargado);

        Rol actualizado = rolRepositorio.buscarPorId(rol.getId()).orElseThrow();
        assertThat(actualizado.getPermisos()).containsExactlyInAnyOrder(ENVIO_CONSULTAR, PAGO_CONSULTAR);
        assertThat(actualizado.getVersion()).isEqualTo(1L);
    }

    @Test
    void debeBuscarVariosRolesPorSusIdsOmitiendoLosQueNoExisten() {
        Rol uno = Rol.crear(RolId.nuevo(), nombreUnico(), DESCRIPCION, Set.of(ENVIO_CREAR));
        Rol otro = Rol.crear(RolId.nuevo(), nombreUnico(), DESCRIPCION, Set.of(PAGO_CONSULTAR));
        rolRepositorio.guardar(uno);
        rolRepositorio.guardar(otro);

        List<Rol> encontrados = rolRepositorio.buscarPorIds(List.of(uno.getId(), otro.getId(), RolId.nuevo()));

        assertThat(encontrados).extracting(Rol::getId).containsExactlyInAnyOrder(uno.getId(), otro.getId());
    }

    @Test
    void noPuedenExistirDosRolesConElMismoNombre() {
        NombreRolVO nombre = nombreUnico();
        rolRepositorio.guardar(Rol.crear(RolId.nuevo(), nombre, DESCRIPCION, Set.of(ENVIO_CREAR)));

        assertThatThrownBy(() -> rolRepositorio.guardar(Rol.crear(RolId.nuevo(), nombre, DESCRIPCION, Set.of(ENVIO_CREAR))))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
