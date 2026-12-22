package com.mueve.app.autorizacion.usuariosistema.command.shared.domain;

import com.mueve.app.autorizacion.rol.command.shared.domain.Rol;
import com.mueve.app.autorizacion.shared.domain.Permiso;
import com.mueve.app.autorizacion.shared.domain.identificador.RolId;
import com.mueve.app.autorizacion.shared.domain.vo.DescripcionRolVO;
import com.mueve.app.autorizacion.shared.domain.vo.MotivoBloqueoVO;
import com.mueve.app.autorizacion.shared.domain.vo.MotivoExcepcionDePermisoVO;
import com.mueve.app.autorizacion.shared.domain.vo.NombreRolVO;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.evento.EstadoDeUsuarioSistemaCambiado;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.evento.PermisoConcedidoAUsuarioSistema;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.evento.PermisoRestablecidoEnUsuarioSistema;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.evento.PermisoRevocadoAUsuarioSistema;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.evento.RolAsignadoAUsuarioSistema;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.evento.RolRetiradoDeUsuarioSistema;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.evento.UsuarioSistemaCreado;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.exception.TransicionDeEstadoInvalidaException;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.exception.UsuarioSistemaSinRolesException;
import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

import static com.mueve.app.autorizacion.shared.domain.Permiso.ENVIO_CONSULTAR;
import static com.mueve.app.autorizacion.shared.domain.Permiso.ENVIO_CREAR;
import static com.mueve.app.autorizacion.shared.domain.Permiso.PAGO_REEMBOLSAR;
import static com.mueve.app.autorizacion.shared.domain.Permiso.USUARIO_BLOQUEAR;
import static com.mueve.app.autorizacion.usuariosistema.command.shared.domain.EstadoUsuarioSistema.ACTIVO;
import static com.mueve.app.autorizacion.usuariosistema.command.shared.domain.EstadoUsuarioSistema.BLOQUEADO;
import static com.mueve.app.autorizacion.usuariosistema.command.shared.domain.EstadoUsuarioSistema.DESACTIVADO;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UsuarioSistemaTest {

    private static final MotivoBloqueoVO MOTIVO = MotivoBloqueoVO.of("Suplantación de identidad");
    private static final MotivoExcepcionDePermisoVO MOTIVO_EXCEPCION =
            MotivoExcepcionDePermisoVO.of("Tres cancelaciones de viaje seguidas");
    private static final MotivoExcepcionDePermisoVO OTRO_MOTIVO_EXCEPCION =
            MotivoExcepcionDePermisoVO.of("Reclamo de un cliente en revisión");
    private static final Rol CLIENTE = rol("CLIENTE", ENVIO_CREAR, ENVIO_CONSULTAR);
    private static final Rol SOPORTE = rol("SOPORTE", ENVIO_CONSULTAR, USUARIO_BLOQUEAR);
    private static final Rol FINANZAS = rol("FINANZAS", PAGO_REEMBOLSAR);

    private static Rol rol(String nombre, Permiso... permisos) {
        return Rol.crear(RolId.nuevo(), NombreRolVO.of(nombre), DescripcionRolVO.of("Rol " + nombre),
                Arrays.asList(permisos));
    }

    private static UsuarioSistema unUsuarioSistemaActivo() {
        UsuarioSistema usuarioSistema = UsuarioSistema.crearPara(UsuarioSistemaId.nuevo(), UsuarioId.nuevo(), Set.of(CLIENTE.getId()));
        usuarioSistema.extraerEventos();
        return usuarioSistema;
    }

    @Test
    void naceActivoYPuedeOperar() {
        UsuarioId usuarioId = UsuarioId.nuevo();

        UsuarioSistema usuarioSistema = UsuarioSistema.crearPara(UsuarioSistemaId.nuevo(), usuarioId, Set.of(CLIENTE.getId()));

        assertThat(usuarioSistema.getEstado()).isEqualTo(ACTIVO);
        assertThat(usuarioSistema.puedeOperar()).isTrue();
        assertThat(usuarioSistema.getMotivoBloqueo()).isEmpty();
        assertThat(usuarioSistema.extraerEventos())
                .singleElement()
                .isInstanceOfSatisfying(UsuarioSistemaCreado.class,
                        evento -> {
                            assertThat(evento.usuarioId()).isEqualTo(usuarioId.valor());
                            assertThat(evento.rolesIds()).containsExactly(CLIENTE.getId().valor());
                        });
    }

    @Test
    void desactivarYReactivar() {
        UsuarioSistema usuarioSistema = unUsuarioSistemaActivo();

        usuarioSistema.desactivar();
        assertThat(usuarioSistema.getEstado()).isEqualTo(DESACTIVADO);
        assertThat(usuarioSistema.puedeOperar()).isFalse();

        usuarioSistema.reactivar();
        assertThat(usuarioSistema.getEstado()).isEqualTo(ACTIVO);
        assertThat(usuarioSistema.extraerEventos()).hasSize(2);
    }

    @Test
    void bloquearGuardaElMotivoYEmiteEvento() {
        UsuarioSistema usuarioSistema = unUsuarioSistemaActivo();

        usuarioSistema.bloquear(MOTIVO);

        assertThat(usuarioSistema.getEstado()).isEqualTo(BLOQUEADO);
        assertThat(usuarioSistema.puedeOperar()).isFalse();
        assertThat(usuarioSistema.getMotivoBloqueo()).contains(MOTIVO);
        assertThat(usuarioSistema.extraerEventos())
                .singleElement()
                .isInstanceOfSatisfying(EstadoDeUsuarioSistemaCambiado.class, evento -> {
                    assertThat(evento.estadoAnterior()).isEqualTo(ACTIVO);
                    assertThat(evento.estadoNuevo()).isEqualTo(BLOQUEADO);
                    assertThat(evento.motivo()).isEqualTo(MOTIVO.getValor());
                });
    }

    @Test
    void sePuedeBloquearUnaCuentaDesactivada() {
        UsuarioSistema usuarioSistema = unUsuarioSistemaActivo();
        usuarioSistema.desactivar();

        usuarioSistema.bloquear(MOTIVO);

        assertThat(usuarioSistema.getEstado()).isEqualTo(BLOQUEADO);
    }

    @Test
    void desbloquearVuelveAActivoYBorraElMotivo() {
        UsuarioSistema usuarioSistema = unUsuarioSistemaActivo();
        usuarioSistema.bloquear(MOTIVO);

        usuarioSistema.desbloquear();

        assertThat(usuarioSistema.getEstado()).isEqualTo(ACTIVO);
        assertThat(usuarioSistema.getMotivoBloqueo()).isEmpty();
    }

    @Test
    void unaCuentaBloqueadaNoSePuedeReactivarNiDesactivar() {
        UsuarioSistema usuarioSistema = unUsuarioSistemaActivo();
        usuarioSistema.bloquear(MOTIVO);

        assertThatThrownBy(usuarioSistema::reactivar)
                .isInstanceOf(TransicionDeEstadoInvalidaException.class)
                .hasMessage("No se puede reactivar un usuario del sistema en estado BLOQUEADO");
        assertThatThrownBy(usuarioSistema::desactivar).isInstanceOf(TransicionDeEstadoInvalidaException.class);
        assertThat(usuarioSistema.getEstado()).isEqualTo(BLOQUEADO);
    }

    @Test
    void noSePuedeRepetirLaMismaTransicion() {
        UsuarioSistema usuarioSistema = unUsuarioSistemaActivo();

        assertThatThrownBy(usuarioSistema::reactivar).isInstanceOf(TransicionDeEstadoInvalidaException.class);
        assertThatThrownBy(usuarioSistema::desbloquear).isInstanceOf(TransicionDeEstadoInvalidaException.class);
        usuarioSistema.bloquear(MOTIVO);
        assertThatThrownBy(() -> usuarioSistema.bloquear(MOTIVO)).isInstanceOf(TransicionDeEstadoInvalidaException.class);
    }

    @Test
    void bloquearExigeMotivo() {
        UsuarioSistema usuarioSistema = unUsuarioSistemaActivo();

        assertThatThrownBy(() -> usuarioSistema.bloquear(null))
                .isInstanceOf(ValorInvalidoException.class)
                .extracting("campo").isEqualTo("motivoBloqueo");
    }

    @Test
    void reconstituirExigeMotivoSoloSiEstaBloqueado() {
        assertThatThrownBy(() -> UsuarioSistema.reconstituir(UsuarioSistemaId.nuevo(), 0L, UsuarioId.nuevo(), BLOQUEADO, null, Set.of(CLIENTE.getId()), Set.of()))
                .isInstanceOf(ValorInvalidoException.class);
        assertThatThrownBy(() -> UsuarioSistema.reconstituir(UsuarioSistemaId.nuevo(), 0L, UsuarioId.nuevo(), ACTIVO, MOTIVO, Set.of(CLIENTE.getId()), Set.of()))
                .isInstanceOf(ValorInvalidoException.class);
    }

    @Test
    void reconstituirRechazaDosExcepcionesParaElMismoPermiso() {
        List<ExcepcionDePermiso> excepciones = List.of(
                ExcepcionDePermiso.concesion(PAGO_REEMBOLSAR, MOTIVO_EXCEPCION),
                ExcepcionDePermiso.revocacion(PAGO_REEMBOLSAR, MOTIVO_EXCEPCION));

        assertThatThrownBy(() -> UsuarioSistema.reconstituir(UsuarioSistemaId.nuevo(), 0L, UsuarioId.nuevo(), ACTIVO,
                null, Set.of(CLIENTE.getId()), excepciones))
                .isInstanceOf(ValorInvalidoException.class)
                .extracting("campo").isEqualTo("excepcionesDePermiso");
        assertThatThrownBy(() -> UsuarioSistema.reconstituir(UsuarioSistemaId.nuevo(), 0L, UsuarioId.nuevo(), ACTIVO,
                null, Set.of(CLIENTE.getId()), Arrays.asList((ExcepcionDePermiso) null)))
                .isInstanceOf(ValorInvalidoException.class);
    }

    // ---- Roles y permisos ----

    @Test
    void noSePuedeCrearSinRoles() {
        assertThatThrownBy(() -> UsuarioSistema.crearPara(UsuarioSistemaId.nuevo(), UsuarioId.nuevo(), Set.of()))
                .isInstanceOf(ValorInvalidoException.class);
        assertThatThrownBy(() -> UsuarioSistema.crearPara(UsuarioSistemaId.nuevo(), UsuarioId.nuevo(),
                Arrays.asList(CLIENTE.getId(), null)))
                .isInstanceOf(ValorInvalidoException.class);
    }

    @Test
    void asignarUnRolNuevoEmiteEvento() {
        UsuarioSistema usuarioSistema = unUsuarioSistemaActivo();

        usuarioSistema.asignarRol(SOPORTE.getId());

        assertThat(usuarioSistema.getRoles()).containsExactlyInAnyOrder(CLIENTE.getId(), SOPORTE.getId());
        assertThat(usuarioSistema.tieneRol(SOPORTE.getId())).isTrue();
        assertThat(usuarioSistema.extraerEventos())
                .singleElement()
                .isInstanceOfSatisfying(RolAsignadoAUsuarioSistema.class,
                        evento -> assertThat(evento.rolId()).isEqualTo(SOPORTE.getId().valor()));
    }

    @Test
    void asignarUnRolQueYaTieneNoCambiaNada() {
        UsuarioSistema usuarioSistema = unUsuarioSistemaActivo();

        usuarioSistema.asignarRol(CLIENTE.getId());

        assertThat(usuarioSistema.getRoles()).containsExactly(CLIENTE.getId());
        assertThat(usuarioSistema.extraerEventos()).isEmpty();
    }

    @Test
    void retirarUnRolEmiteEvento() {
        UsuarioSistema usuarioSistema = unUsuarioSistemaActivo();
        usuarioSistema.asignarRol(SOPORTE.getId());
        usuarioSistema.extraerEventos();

        usuarioSistema.retirarRol(CLIENTE.getId());

        assertThat(usuarioSistema.getRoles()).containsExactly(SOPORTE.getId());
        assertThat(usuarioSistema.extraerEventos())
                .singleElement()
                .isInstanceOfSatisfying(RolRetiradoDeUsuarioSistema.class,
                        evento -> assertThat(evento.rolId()).isEqualTo(CLIENTE.getId().valor()));
    }

    @Test
    void retirarUnRolQueNoTieneNoCambiaNada() {
        UsuarioSistema usuarioSistema = unUsuarioSistemaActivo();

        usuarioSistema.retirarRol(SOPORTE.getId());

        assertThat(usuarioSistema.getRoles()).containsExactly(CLIENTE.getId());
        assertThat(usuarioSistema.extraerEventos()).isEmpty();
    }

    @Test
    void noSePuedeRetirarElUltimoRol() {
        UsuarioSistema usuarioSistema = unUsuarioSistemaActivo();

        assertThatThrownBy(() -> usuarioSistema.retirarRol(CLIENTE.getId()))
                .isInstanceOf(UsuarioSistemaSinRolesException.class);
        assertThat(usuarioSistema.getRoles()).containsExactly(CLIENTE.getId());
    }

    @Test
    void susPermisosSonLaUnionDeLosDeSusRoles() {
        UsuarioSistema usuarioSistema = unUsuarioSistemaActivo();
        usuarioSistema.asignarRol(SOPORTE.getId());

        assertThat(usuarioSistema.permisos(List.of(CLIENTE, SOPORTE)))
                .containsExactlyInAnyOrder(ENVIO_CREAR, ENVIO_CONSULTAR, USUARIO_BLOQUEAR);
    }

    @Test
    void losRolesCargadosQueNoTieneNoLeDanPermisos() {
        UsuarioSistema usuarioSistema = unUsuarioSistemaActivo();

        assertThat(usuarioSistema.permisos(List.of(CLIENTE, FINANZAS))).doesNotContain(PAGO_REEMBOLSAR);
        assertThat(usuarioSistema.puede(PAGO_REEMBOLSAR, List.of(CLIENTE, FINANZAS))).isFalse();
    }

    @Test
    void puedeRealizarUnaAccionSiEstaActivoYTieneElPermiso() {
        UsuarioSistema usuarioSistema = unUsuarioSistemaActivo();

        assertThat(usuarioSistema.puede(ENVIO_CREAR, List.of(CLIENTE))).isTrue();
        assertThat(usuarioSistema.puede(USUARIO_BLOQUEAR, List.of(CLIENTE))).isFalse();
    }

    @Test
    void unaCuentaQueNoPuedeOperarNoTienePermisoParaNada() {
        UsuarioSistema usuarioSistema = unUsuarioSistemaActivo();
        usuarioSistema.bloquear(MOTIVO);

        assertThat(usuarioSistema.permisos(List.of(CLIENTE))).contains(ENVIO_CREAR);
        assertThat(usuarioSistema.puede(ENVIO_CREAR, List.of(CLIENTE))).isFalse();
    }

    @Test
    void losRolesExpuestosNoSePuedenModificarDesdeFuera() {
        UsuarioSistema usuarioSistema = unUsuarioSistemaActivo();

        assertThatThrownBy(() -> usuarioSistema.getRoles().add(SOPORTE.getId()))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    // ---- Excepciones de permiso por cuenta ----

    @Test
    void revocarUnPermisoDelRolSoloAfectaAEsaCuenta() {
        UsuarioSistema afectada = unUsuarioSistemaActivo();
        UsuarioSistema otra = unUsuarioSistemaActivo();

        afectada.revocarPermiso(ENVIO_CREAR, MOTIVO_EXCEPCION);

        assertThat(afectada.permisos(List.of(CLIENTE))).containsExactly(ENVIO_CONSULTAR);
        assertThat(afectada.puede(ENVIO_CREAR, List.of(CLIENTE))).isFalse();
        assertThat(otra.puede(ENVIO_CREAR, List.of(CLIENTE))).isTrue();
        assertThat(CLIENTE.tienePermiso(ENVIO_CREAR)).isTrue();
        assertThat(afectada.excepcionDe(ENVIO_CREAR))
                .contains(ExcepcionDePermiso.revocacion(ENVIO_CREAR, MOTIVO_EXCEPCION));
        assertThat(afectada.extraerEventos())
                .singleElement()
                .isInstanceOfSatisfying(PermisoRevocadoAUsuarioSistema.class, evento -> {
                    assertThat(evento.permiso()).isEqualTo(ENVIO_CREAR);
                    assertThat(evento.motivo()).isEqualTo(MOTIVO_EXCEPCION.getValor());
                });
    }

    @Test
    void concederUnPermisoQueSusRolesNoDan() {
        UsuarioSistema usuarioSistema = unUsuarioSistemaActivo();

        usuarioSistema.concederPermiso(PAGO_REEMBOLSAR, MOTIVO_EXCEPCION);

        assertThat(usuarioSistema.permisos(List.of(CLIENTE)))
                .containsExactlyInAnyOrder(ENVIO_CREAR, ENVIO_CONSULTAR, PAGO_REEMBOLSAR);
        assertThat(usuarioSistema.puede(PAGO_REEMBOLSAR, List.of(CLIENTE))).isTrue();
        assertThat(usuarioSistema.extraerEventos())
                .singleElement()
                .isInstanceOf(PermisoConcedidoAUsuarioSistema.class);
    }

    @Test
    void unaExcepcionSigueVigenteAunqueCambieElRol() {
        Rol conductor = rol("CONDUCTOR", ENVIO_CONSULTAR);
        UsuarioSistema usuarioSistema = UsuarioSistema.crearPara(UsuarioSistemaId.nuevo(), UsuarioId.nuevo(),
                Set.of(conductor.getId()));
        usuarioSistema.revocarPermiso(ENVIO_CREAR, MOTIVO_EXCEPCION);

        conductor.agregarPermiso(ENVIO_CREAR);

        assertThat(usuarioSistema.puede(ENVIO_CREAR, List.of(conductor))).isFalse();
    }

    @Test
    void revocarReemplazaUnaConcesionDelMismoPermiso() {
        UsuarioSistema usuarioSistema = unUsuarioSistemaActivo();
        usuarioSistema.concederPermiso(PAGO_REEMBOLSAR, MOTIVO_EXCEPCION);

        usuarioSistema.revocarPermiso(PAGO_REEMBOLSAR, OTRO_MOTIVO_EXCEPCION);

        assertThat(usuarioSistema.getExcepcionesDePermiso())
                .containsExactly(ExcepcionDePermiso.revocacion(PAGO_REEMBOLSAR, OTRO_MOTIVO_EXCEPCION));
        assertThat(usuarioSistema.puede(PAGO_REEMBOLSAR, List.of(CLIENTE))).isFalse();
    }

    @Test
    void repetirLaMismaExcepcionNoCambiaNadaPeroCambiarElMotivoSi() {
        UsuarioSistema usuarioSistema = unUsuarioSistemaActivo();
        usuarioSistema.revocarPermiso(ENVIO_CREAR, MOTIVO_EXCEPCION);
        usuarioSistema.extraerEventos();

        usuarioSistema.revocarPermiso(ENVIO_CREAR, MOTIVO_EXCEPCION);
        assertThat(usuarioSistema.extraerEventos()).isEmpty();

        usuarioSistema.revocarPermiso(ENVIO_CREAR, OTRO_MOTIVO_EXCEPCION);
        assertThat(usuarioSistema.extraerEventos()).singleElement().isInstanceOf(PermisoRevocadoAUsuarioSistema.class);
        assertThat(usuarioSistema.excepcionDe(ENVIO_CREAR).orElseThrow().getMotivo()).isEqualTo(OTRO_MOTIVO_EXCEPCION);
    }

    @Test
    void restablecerVuelveALosPermisosDeSusRoles() {
        UsuarioSistema usuarioSistema = unUsuarioSistemaActivo();
        usuarioSistema.revocarPermiso(ENVIO_CREAR, MOTIVO_EXCEPCION);
        usuarioSistema.extraerEventos();

        usuarioSistema.restablecerPermiso(ENVIO_CREAR);

        assertThat(usuarioSistema.puede(ENVIO_CREAR, List.of(CLIENTE))).isTrue();
        assertThat(usuarioSistema.getExcepcionesDePermiso()).isEmpty();
        assertThat(usuarioSistema.extraerEventos())
                .singleElement()
                .isInstanceOfSatisfying(PermisoRestablecidoEnUsuarioSistema.class,
                        evento -> assertThat(evento.permiso()).isEqualTo(ENVIO_CREAR));
    }

    @Test
    void restablecerUnPermisoSinExcepcionNoCambiaNada() {
        UsuarioSistema usuarioSistema = unUsuarioSistemaActivo();

        usuarioSistema.restablecerPermiso(ENVIO_CREAR);

        assertThat(usuarioSistema.extraerEventos()).isEmpty();
    }

    @Test
    void unPermisoConcedidoNoSirveSiLaCuentaNoPuedeOperar() {
        UsuarioSistema usuarioSistema = unUsuarioSistemaActivo();
        usuarioSistema.concederPermiso(PAGO_REEMBOLSAR, MOTIVO_EXCEPCION);
        usuarioSistema.bloquear(MOTIVO);

        assertThat(usuarioSistema.puede(PAGO_REEMBOLSAR, List.of(CLIENTE))).isFalse();
    }

    @Test
    void lasExcepcionesExigenPermisoYMotivo() {
        UsuarioSistema usuarioSistema = unUsuarioSistemaActivo();

        assertThatThrownBy(() -> usuarioSistema.revocarPermiso(ENVIO_CREAR, null))
                .isInstanceOf(ValorInvalidoException.class)
                .extracting("campo").isEqualTo("motivoExcepcionDePermiso");
        assertThatThrownBy(() -> usuarioSistema.concederPermiso(null, MOTIVO_EXCEPCION))
                .isInstanceOf(ValorInvalidoException.class);
        assertThatThrownBy(() -> usuarioSistema.restablecerPermiso(null))
                .isInstanceOf(ValorInvalidoException.class);
        assertThat(usuarioSistema.getExcepcionesDePermiso()).isEmpty();
    }

    @Test
    void lasExcepcionesExpuestasNoSePuedenModificarDesdeFuera() {
        UsuarioSistema usuarioSistema = unUsuarioSistemaActivo();

        assertThatThrownBy(() -> usuarioSistema.getExcepcionesDePermiso()
                .add(ExcepcionDePermiso.concesion(PAGO_REEMBOLSAR, MOTIVO_EXCEPCION)))
                .isInstanceOf(UnsupportedOperationException.class);
    }
}
