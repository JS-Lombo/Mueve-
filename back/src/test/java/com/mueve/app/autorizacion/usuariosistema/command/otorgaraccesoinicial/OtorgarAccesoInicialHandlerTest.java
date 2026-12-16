package com.mueve.app.autorizacion.usuariosistema.command.otorgaraccesoinicial;

import com.mueve.app.autorizacion.rol.command.shared.domain.Rol;
import com.mueve.app.autorizacion.rol.command.shared.domain.RolRepositorio;
import com.mueve.app.autorizacion.rol.command.shared.domain.exception.RolInicialNoConfiguradoException;
import com.mueve.app.autorizacion.shared.domain.identificador.RolId;
import com.mueve.app.autorizacion.shared.domain.vo.DescripcionRolVO;
import com.mueve.app.autorizacion.shared.domain.vo.NombreRolVO;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.EstadoUsuarioSistema;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.UsuarioSistema;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.UsuarioSistemaId;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.UsuarioSistemaRepositorio;
import com.mueve.app.shared.domain.acceso.PerfilDeAcceso;
import com.mueve.app.shared.domain.evento.PersonaRegistrada;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Instant;
import java.util.Optional;
import java.util.Set;

import static com.mueve.app.autorizacion.shared.domain.Permiso.ENVIO_ACTUALIZAR_ESTADO;
import static com.mueve.app.autorizacion.shared.domain.Permiso.ENVIO_CONSULTAR;
import static com.mueve.app.autorizacion.shared.domain.Permiso.ENVIO_CREAR;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class OtorgarAccesoInicialHandlerTest {

    private static final Rol CLIENTE = Rol.crear(RolId.nuevo(), NombreRolVO.of("CLIENTE"),
            DescripcionRolVO.of("Rol de clientes"), Set.of(ENVIO_CREAR, ENVIO_CONSULTAR));
    private static final Rol CONDUCTOR = Rol.crear(RolId.nuevo(), NombreRolVO.of("CONDUCTOR"),
            DescripcionRolVO.of("Rol de conductores"), Set.of(ENVIO_CONSULTAR, ENVIO_ACTUALIZAR_ESTADO));

    private final RolRepositorio rolRepositorio = mock(RolRepositorio.class);
    private final UsuarioSistemaRepositorio usuarioSistemaRepositorio = mock(UsuarioSistemaRepositorio.class);
    private final OtorgarAccesoInicialHandler handler =
            new OtorgarAccesoInicialHandler(rolRepositorio, usuarioSistemaRepositorio);

    private static PersonaRegistrada registradaComo(UsuarioId usuarioId, PerfilDeAcceso perfil) {
        return new PersonaRegistrada(usuarioId, perfil, Instant.now());
    }

    @Test
    void debeCrearLaCuentaConElRolDelPerfil() {
        UsuarioId usuarioId = UsuarioId.nuevo();
        when(rolRepositorio.buscarPorNombre(NombreRolVO.of("CLIENTE"))).thenReturn(Optional.of(CLIENTE));

        handler.otorgarAccesoInicial(registradaComo(usuarioId, PerfilDeAcceso.CLIENTE));

        ArgumentCaptor<UsuarioSistema> guardada = ArgumentCaptor.forClass(UsuarioSistema.class);
        verify(usuarioSistemaRepositorio).guardar(guardada.capture());
        UsuarioSistema cuenta = guardada.getValue();
        assertThat(cuenta.getUsuarioId()).isEqualTo(usuarioId);
        assertThat(cuenta.getRoles()).containsExactly(CLIENTE.getId());
        assertThat(cuenta.getEstado()).isEqualTo(EstadoUsuarioSistema.ACTIVO);
        assertThat(cuenta.permisos(Set.of(CLIENTE))).containsExactlyInAnyOrder(ENVIO_CREAR, ENVIO_CONSULTAR);
    }

    @Test
    void siYaTieneCuentaLeAgregaElRolNuevo() {
        UsuarioId usuarioId = UsuarioId.nuevo();
        UsuarioSistema cuentaDeCliente = UsuarioSistema.crearPara(UsuarioSistemaId.nuevo(), usuarioId, Set.of(CLIENTE.getId()));
        when(rolRepositorio.buscarPorNombre(NombreRolVO.of("CONDUCTOR"))).thenReturn(Optional.of(CONDUCTOR));
        when(usuarioSistemaRepositorio.buscarPorUsuarioId(usuarioId)).thenReturn(Optional.of(cuentaDeCliente));

        handler.otorgarAccesoInicial(registradaComo(usuarioId, PerfilDeAcceso.CONDUCTOR));

        verify(usuarioSistemaRepositorio).guardar(cuentaDeCliente);
        assertThat(cuentaDeCliente.getRoles()).containsExactlyInAnyOrder(CLIENTE.getId(), CONDUCTOR.getId());
    }

    @Test
    void siNoExisteElRolDelPerfilFallaSinCrearLaCuenta() {
        when(rolRepositorio.buscarPorNombre(any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> handler.otorgarAccesoInicial(registradaComo(UsuarioId.nuevo(), PerfilDeAcceso.CLIENTE)))
                .isInstanceOf(RolInicialNoConfiguradoException.class);
        verify(usuarioSistemaRepositorio, never()).guardar(any());
    }
}
