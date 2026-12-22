package com.mueve.app.autorizacion.usuariosistema.command.shared.infrastructure.persistence;

import com.mueve.app.autorizacion.rol.command.shared.domain.Rol;
import com.mueve.app.autorizacion.rol.command.shared.domain.RolRepositorio;
import com.mueve.app.autorizacion.shared.domain.Permiso;
import com.mueve.app.autorizacion.shared.domain.identificador.RolId;
import com.mueve.app.autorizacion.shared.domain.vo.DescripcionRolVO;
import com.mueve.app.autorizacion.shared.domain.vo.MotivoBloqueoVO;
import com.mueve.app.autorizacion.shared.domain.vo.MotivoExcepcionDePermisoVO;
import com.mueve.app.autorizacion.shared.domain.vo.NombreRolVO;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.EstadoUsuarioSistema;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.ExcepcionDePermiso;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.UsuarioSistema;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.UsuarioSistemaId;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.UsuarioSistemaRepositorio;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import com.mueve.app.soporte.PruebaIntegracion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.Set;
import java.util.UUID;

import static com.mueve.app.autorizacion.shared.domain.Permiso.ENVIO_CREAR;
import static com.mueve.app.autorizacion.shared.domain.Permiso.PAGO_REEMBOLSAR;
import static com.mueve.app.autorizacion.shared.domain.Permiso.USUARIO_BLOQUEAR;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UsuarioSistemaRepositorioAdapterIT extends PruebaIntegracion {

    @Autowired
    private UsuarioSistemaRepositorio usuarioSistemaRepositorio;

    @Autowired
    private RolRepositorio rolRepositorio;

    private Rol cliente;
    private Rol soporte;

    @BeforeEach
    void crearRoles() {
        cliente = rolNuevo(ENVIO_CREAR);
        soporte = rolNuevo(USUARIO_BLOQUEAR);
    }

    private Rol rolNuevo(Permiso permiso) {
        Rol rol = Rol.crear(RolId.nuevo(), NombreRolVO.of("ROL_" + UUID.randomUUID().toString().substring(0, 8)),
                DescripcionRolVO.of("Rol de prueba de integración"), Set.of(permiso));
        rolRepositorio.guardar(rol);
        return rol;
    }

    private UsuarioSistema cuentaNuevaPara(UsuarioId usuarioId) {
        return UsuarioSistema.crearPara(UsuarioSistemaId.nuevo(), usuarioId, Set.of(cliente.getId()));
    }

    @Test
    void debeGuardarYBuscarPorIdYPorUsuario() {
        UsuarioId usuarioId = UsuarioId.nuevo();
        UsuarioSistema usuarioSistema = cuentaNuevaPara(usuarioId);

        usuarioSistemaRepositorio.guardar(usuarioSistema);

        UsuarioSistema porId = usuarioSistemaRepositorio.buscarPorId(usuarioSistema.getId()).orElseThrow();
        assertThat(porId.getUsuarioId()).isEqualTo(usuarioId);
        assertThat(porId.getEstado()).isEqualTo(EstadoUsuarioSistema.ACTIVO);
        assertThat(porId.getRoles()).containsExactly(cliente.getId());
        assertThat(usuarioSistemaRepositorio.buscarPorUsuarioId(usuarioId)).isPresent();
        assertThat(usuarioSistemaRepositorio.existeParaUsuario(usuarioId)).isTrue();
        assertThat(usuarioSistemaRepositorio.existeParaUsuario(UsuarioId.nuevo())).isFalse();
    }

    @Test
    void debePersistirElBloqueoConSuMotivoYElDesbloqueo() {
        UsuarioSistema usuarioSistema = cuentaNuevaPara(UsuarioId.nuevo());
        usuarioSistemaRepositorio.guardar(usuarioSistema);

        UsuarioSistema cargado = usuarioSistemaRepositorio.buscarPorId(usuarioSistema.getId()).orElseThrow();
        cargado.bloquear(MotivoBloqueoVO.of("Incumplimiento de términos"));
        usuarioSistemaRepositorio.guardar(cargado);

        UsuarioSistema bloqueado = usuarioSistemaRepositorio.buscarPorId(usuarioSistema.getId()).orElseThrow();
        assertThat(bloqueado.getEstado()).isEqualTo(EstadoUsuarioSistema.BLOQUEADO);
        assertThat(bloqueado.getMotivoBloqueo()).contains(MotivoBloqueoVO.of("Incumplimiento de términos"));

        bloqueado.desbloquear();
        usuarioSistemaRepositorio.guardar(bloqueado);

        UsuarioSistema desbloqueado = usuarioSistemaRepositorio.buscarPorId(usuarioSistema.getId()).orElseThrow();
        assertThat(desbloqueado.getEstado()).isEqualTo(EstadoUsuarioSistema.ACTIVO);
        assertThat(desbloqueado.getMotivoBloqueo()).isEmpty();
        assertThat(desbloqueado.getVersion()).isEqualTo(2L);
    }

    @Test
    void unUsuarioNoPuedeTenerDosCuentasEnLaAplicacion() {
        UsuarioId usuarioId = UsuarioId.nuevo();
        usuarioSistemaRepositorio.guardar(cuentaNuevaPara(usuarioId));

        assertThatThrownBy(() -> usuarioSistemaRepositorio.guardar(cuentaNuevaPara(usuarioId)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void debePersistirLosRolesAsignadosYRetirados() {
        UsuarioSistema usuarioSistema = cuentaNuevaPara(UsuarioId.nuevo());
        usuarioSistemaRepositorio.guardar(usuarioSistema);

        UsuarioSistema cargado = usuarioSistemaRepositorio.buscarPorId(usuarioSistema.getId()).orElseThrow();
        cargado.asignarRol(soporte.getId());
        cargado.retirarRol(cliente.getId());
        usuarioSistemaRepositorio.guardar(cargado);

        UsuarioSistema actualizado = usuarioSistemaRepositorio.buscarPorId(usuarioSistema.getId()).orElseThrow();
        assertThat(actualizado.getRoles()).containsExactly(soporte.getId());
        assertThat(actualizado.getVersion()).isEqualTo(1L);
        assertThat(actualizado.puede(USUARIO_BLOQUEAR, rolRepositorio.buscarPorIds(actualizado.getRoles()))).isTrue();
        assertThat(actualizado.puede(ENVIO_CREAR, rolRepositorio.buscarPorIds(actualizado.getRoles()))).isFalse();
    }

    @Test
    void noSePuedeAsignarUnRolQueNoExiste() {
        UsuarioSistema usuarioSistema = UsuarioSistema.crearPara(UsuarioSistemaId.nuevo(), UsuarioId.nuevo(),
                Set.of(RolId.nuevo()));

        assertThatThrownBy(() -> usuarioSistemaRepositorio.guardar(usuarioSistema))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void debePersistirLasExcepcionesDePermisoConSuMotivo() {
        MotivoExcepcionDePermisoVO motivo = MotivoExcepcionDePermisoVO.of("Tres cancelaciones de viaje seguidas");
        MotivoExcepcionDePermisoVO otroMotivo = MotivoExcepcionDePermisoVO.of("Cubre a finanzas durante enero");
        UsuarioSistema afectada = cuentaNuevaPara(UsuarioId.nuevo());
        UsuarioSistema otra = cuentaNuevaPara(UsuarioId.nuevo());
        afectada.revocarPermiso(ENVIO_CREAR, motivo);
        afectada.concederPermiso(PAGO_REEMBOLSAR, otroMotivo);
        usuarioSistemaRepositorio.guardar(afectada);
        usuarioSistemaRepositorio.guardar(otra);

        UsuarioSistema cargada = usuarioSistemaRepositorio.buscarPorId(afectada.getId()).orElseThrow();
        assertThat(cargada.getExcepcionesDePermiso()).containsExactlyInAnyOrder(
                ExcepcionDePermiso.revocacion(ENVIO_CREAR, motivo),
                ExcepcionDePermiso.concesion(PAGO_REEMBOLSAR, otroMotivo));
        assertThat(cargada.puede(ENVIO_CREAR, rolRepositorio.buscarPorIds(cargada.getRoles()))).isFalse();
        assertThat(cargada.puede(PAGO_REEMBOLSAR, rolRepositorio.buscarPorIds(cargada.getRoles()))).isTrue();
        UsuarioSistema otraCargada = usuarioSistemaRepositorio.buscarPorId(otra.getId()).orElseThrow();
        assertThat(otraCargada.puede(ENVIO_CREAR, rolRepositorio.buscarPorIds(otraCargada.getRoles()))).isTrue();

        cargada.restablecerPermiso(ENVIO_CREAR);
        cargada.revocarPermiso(PAGO_REEMBOLSAR, motivo);
        usuarioSistemaRepositorio.guardar(cargada);

        UsuarioSistema actualizada = usuarioSistemaRepositorio.buscarPorId(afectada.getId()).orElseThrow();
        assertThat(actualizada.getExcepcionesDePermiso())
                .containsExactly(ExcepcionDePermiso.revocacion(PAGO_REEMBOLSAR, motivo));
        assertThat(actualizada.getVersion()).isEqualTo(1L);
    }
}
