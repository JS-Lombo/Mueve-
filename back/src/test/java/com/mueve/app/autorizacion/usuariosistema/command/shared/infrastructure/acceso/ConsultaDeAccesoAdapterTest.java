package com.mueve.app.autorizacion.usuariosistema.command.shared.infrastructure.acceso;

import com.mueve.app.autorizacion.rol.command.shared.domain.Rol;
import com.mueve.app.autorizacion.rol.command.shared.domain.RolRepositorio;
import com.mueve.app.autorizacion.shared.domain.identificador.RolId;
import com.mueve.app.autorizacion.shared.domain.vo.DescripcionRolVO;
import com.mueve.app.autorizacion.shared.domain.vo.MotivoBloqueoVO;
import com.mueve.app.autorizacion.shared.domain.vo.MotivoExcepcionDePermisoVO;
import com.mueve.app.autorizacion.shared.domain.vo.NombreRolVO;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.UsuarioSistema;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.UsuarioSistemaId;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.UsuarioSistemaRepositorio;
import com.mueve.app.shared.domain.acceso.AccesoDeUsuario;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static com.mueve.app.autorizacion.shared.domain.Permiso.ENVIO_CONSULTAR;
import static com.mueve.app.autorizacion.shared.domain.Permiso.ENVIO_CREAR;
import static com.mueve.app.autorizacion.shared.domain.Permiso.PAGO_REEMBOLSAR;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ConsultaDeAccesoAdapterTest {

    private static final Rol CLIENTE = Rol.crear(RolId.nuevo(), NombreRolVO.of("CLIENTE"),
            DescripcionRolVO.of("Rol de prueba"), List.of(ENVIO_CREAR, ENVIO_CONSULTAR));

    private final UsuarioSistemaRepositorio usuarioSistemaRepositorio = mock(UsuarioSistemaRepositorio.class);
    private final RolRepositorio rolRepositorio = mock(RolRepositorio.class);
    private final ConsultaDeAccesoAdapter consulta = new ConsultaDeAccesoAdapter(usuarioSistemaRepositorio, rolRepositorio);

    private UsuarioSistema cuentaDe(UsuarioId usuarioId) {
        UsuarioSistema cuenta = UsuarioSistema.crearPara(UsuarioSistemaId.nuevo(), usuarioId, Set.of(CLIENTE.getId()));
        when(usuarioSistemaRepositorio.buscarPorUsuarioId(usuarioId)).thenReturn(Optional.of(cuenta));
        when(rolRepositorio.buscarPorIds(Set.of(CLIENTE.getId()))).thenReturn(List.of(CLIENTE));
        return cuenta;
    }

    @Test
    void devuelveLosPermisosEfectivosDeLaCuenta() {
        UsuarioId usuarioId = UsuarioId.nuevo();
        UsuarioSistema cuenta = cuentaDe(usuarioId);
        cuenta.revocarPermiso(ENVIO_CREAR, MotivoExcepcionDePermisoVO.of("Reclamo en revisión"));
        cuenta.concederPermiso(PAGO_REEMBOLSAR, MotivoExcepcionDePermisoVO.of("Cubre a finanzas"));

        AccesoDeUsuario acceso = consulta.accesoDe(usuarioId).orElseThrow();

        assertThat(acceso.usuarioId()).isEqualTo(usuarioId);
        assertThat(acceso.puedeOperar()).isTrue();
        assertThat(acceso.permisos()).containsExactlyInAnyOrder("ENVIO_CONSULTAR", "PAGO_REEMBOLSAR");
    }

    @Test
    void unaCuentaBloqueadaNoPuedeOperar() {
        UsuarioId usuarioId = UsuarioId.nuevo();
        cuentaDe(usuarioId).bloquear(MotivoBloqueoVO.of("Suplantación de identidad"));

        AccesoDeUsuario acceso = consulta.accesoDe(usuarioId).orElseThrow();

        assertThat(acceso.puedeOperar()).isFalse();
        assertThat(acceso.puede("ENVIO_CREAR")).isFalse();
    }

    @Test
    void sinCuentaNoHayAcceso() {
        UsuarioId usuarioId = UsuarioId.nuevo();
        when(usuarioSistemaRepositorio.buscarPorUsuarioId(usuarioId)).thenReturn(Optional.empty());

        assertThat(consulta.accesoDe(usuarioId)).isEmpty();
    }
}
