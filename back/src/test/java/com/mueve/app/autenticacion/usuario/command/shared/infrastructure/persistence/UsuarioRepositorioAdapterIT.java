package com.mueve.app.autenticacion.usuario.command.shared.infrastructure.persistence;

import com.mueve.app.autenticacion.shared.domain.vo.CorreoElectronicoVO;
import com.mueve.app.autenticacion.shared.domain.vo.DocumentoIdentidadVO;
import com.mueve.app.autenticacion.shared.domain.vo.IdentificadorGoogleVO;
import com.mueve.app.autenticacion.shared.domain.vo.TipoDocumento;
import com.mueve.app.autenticacion.usuario.command.shared.domain.Usuario;
import com.mueve.app.autenticacion.usuario.command.shared.domain.UsuarioMadre;
import com.mueve.app.autenticacion.usuario.command.shared.domain.UsuarioRepositorio;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import com.mueve.app.soporte.PruebaIntegracion;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UsuarioRepositorioAdapterIT extends PruebaIntegracion {

    @Autowired
    private UsuarioRepositorio usuarioRepositorio;

    @Test
    void debeGuardarYRecuperarUnUsuarioConTodosSusDatos() {
        Usuario usuario = UsuarioMadre.unUsuarioNuevo();

        usuarioRepositorio.guardar(usuario);

        Usuario recuperado = usuarioRepositorio.buscarPorId(usuario.getId()).orElseThrow();
        assertThat(recuperado.getVersion()).isZero();
        assertThat(recuperado.getNombre()).isEqualTo(usuario.getNombre());
        assertThat(recuperado.getApellido()).isEqualTo(usuario.getApellido());
        assertThat(recuperado.getDocumentoIdentidad()).isEqualTo(usuario.getDocumentoIdentidad());
        assertThat(recuperado.getCorreoElectronico()).isEqualTo(usuario.getCorreoElectronico());
        assertThat(recuperado.getTelefono()).isEqualTo(usuario.getTelefono());
        assertThat(recuperado.getFechaNacimiento()).isEqualTo(usuario.getFechaNacimiento());
        assertThat(recuperado.extraerEventos()).isEmpty();
    }

    @Test
    void debeEncontrarAUnaPersonaPorSuCuentaDeGoogle() {
        IdentificadorGoogleVO cuentaGoogle = IdentificadorGoogleVO.of("google-" + UsuarioId.nuevo());
        Usuario conGoogle = UsuarioMadre.unUsuarioConGoogle(cuentaGoogle, LocalDate.of(1995, 4, 12), LocalDate.now());
        usuarioRepositorio.guardar(conGoogle);

        assertThat(usuarioRepositorio.buscarPorCuentaGoogle(cuentaGoogle))
                .hasValueSatisfying(encontrado -> assertThat(encontrado.getId()).isEqualTo(conGoogle.getId()));
        assertThat(usuarioRepositorio.buscarPorCuentaGoogle(IdentificadorGoogleVO.of("google-" + UsuarioId.nuevo())))
                .isEmpty();
    }

    @Test
    void debeActualizarUnUsuarioExistenteIncrementandoLaVersion() {
        Usuario usuario = UsuarioMadre.unUsuarioNuevo();
        usuarioRepositorio.guardar(usuario);

        Usuario cargado = usuarioRepositorio.buscarPorId(usuario.getId()).orElseThrow();
        CorreoElectronicoVO nuevoCorreo = CorreoElectronicoVO.of("actualizado." + usuario.getId() + "@mueve.com");
        cargado.cambiarCorreoElectronico(nuevoCorreo);
        usuarioRepositorio.guardar(cargado);

        Usuario actualizado = usuarioRepositorio.buscarPorId(usuario.getId()).orElseThrow();
        assertThat(actualizado.getCorreoElectronico()).isEqualTo(nuevoCorreo);
        assertThat(actualizado.getVersion()).isEqualTo(1L);
    }

    @Test
    void debeRechazarGuardarUnaVersionDesactualizada() {
        Usuario usuario = UsuarioMadre.unUsuarioNuevo();
        usuarioRepositorio.guardar(usuario);
        Usuario copiaA = usuarioRepositorio.buscarPorId(usuario.getId()).orElseThrow();
        Usuario copiaB = usuarioRepositorio.buscarPorId(usuario.getId()).orElseThrow();

        copiaA.cambiarCorreoElectronico(CorreoElectronicoVO.of("a." + usuario.getId() + "@mueve.com"));
        usuarioRepositorio.guardar(copiaA);
        copiaB.cambiarCorreoElectronico(CorreoElectronicoVO.of("b." + usuario.getId() + "@mueve.com"));

        assertThatThrownBy(() -> usuarioRepositorio.guardar(copiaB))
                .isInstanceOf(ObjectOptimisticLockingFailureException.class);
    }

    @Test
    void debeIndicarSiExistenElCorreoYElDocumento() {
        Usuario usuario = UsuarioMadre.unUsuarioNuevo();
        usuarioRepositorio.guardar(usuario);

        assertThat(usuarioRepositorio.existeConCorreoElectronico(usuario.getCorreoElectronico())).isTrue();
        assertThat(usuarioRepositorio.existeConDocumentoIdentidad(usuario.getDocumentoIdentidad())).isTrue();
        assertThat(usuarioRepositorio.existeConCorreoElectronico(CorreoElectronicoVO.of("nadie." + usuario.getId() + "@mueve.com"))).isFalse();
        assertThat(usuarioRepositorio.existeConDocumentoIdentidad(
                DocumentoIdentidadVO.of(TipoDocumento.PASAPORTE, usuario.getDocumentoIdentidad().getNumero()))).isFalse();
    }

    @Test
    void laBaseDeDatosImpideDosUsuariosConElMismoCorreo() {
        Usuario primero = UsuarioMadre.unUsuarioNuevo();
        usuarioRepositorio.guardar(primero);
        Usuario segundo = UsuarioMadre.unUsuarioNuevo();
        segundo.cambiarCorreoElectronico(primero.getCorreoElectronico());

        assertThatThrownBy(() -> usuarioRepositorio.guardar(segundo))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void buscarUnUsuarioInexistenteDevuelveVacio() {
        assertThat(usuarioRepositorio.buscarPorId(UsuarioId.nuevo())).isEmpty();
    }

    @Test
    void debeGuardarLaCuentaDeGoogleEIndicarSiYaEstaRegistrada() {
        IdentificadorGoogleVO cuentaGoogle = IdentificadorGoogleVO.of("google-" + UsuarioId.nuevo().valor());
        Usuario usuario = UsuarioMadre.unUsuarioConGoogle(cuentaGoogle, LocalDate.of(1990, 1, 1), LocalDate.now());
        assertThat(usuarioRepositorio.existeConCuentaGoogle(cuentaGoogle)).isFalse();

        usuarioRepositorio.guardar(usuario);

        assertThat(usuarioRepositorio.existeConCuentaGoogle(cuentaGoogle)).isTrue();
        assertThat(usuarioRepositorio.buscarPorId(usuario.getId()).orElseThrow().getCuentaGoogle()).contains(cuentaGoogle);
    }
}
