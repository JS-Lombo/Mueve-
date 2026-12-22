package com.mueve.app.autenticacion.sesion.command.iniciarsesioncongoogle;

import com.mueve.app.autenticacion.sesion.command.shared.domain.CredencialesDeSesion;
import com.mueve.app.autenticacion.sesion.command.shared.domain.PoliticaDeSesion;
import com.mueve.app.autenticacion.sesion.command.shared.domain.Sesion;
import com.mueve.app.autenticacion.sesion.command.shared.domain.SesionId;
import com.mueve.app.autenticacion.sesion.command.shared.domain.SesionRepositorio;
import com.mueve.app.autenticacion.sesion.command.shared.domain.TokenDeRenovacion;
import com.mueve.app.autenticacion.shared.domain.exception.CuentaGoogleNoRegistradaException;
import com.mueve.app.autenticacion.shared.domain.exception.CuentaSinAccesoException;
import com.mueve.app.autenticacion.shared.domain.google.IdentidadGoogle;
import com.mueve.app.autenticacion.shared.domain.google.VerificadorDeCuentaGoogle;
import com.mueve.app.autenticacion.shared.domain.token.EmisorDeTokenDeAcceso;
import com.mueve.app.autenticacion.usuario.command.shared.domain.Usuario;
import com.mueve.app.autenticacion.usuario.command.shared.domain.UsuarioRepositorio;
import com.mueve.app.shared.domain.acceso.AccesoDeUsuario;
import com.mueve.app.shared.domain.acceso.ConsultaDeAcceso;
import com.mueve.app.shared.infrastructure.persistence.escritura.TransaccionEscritura;
import org.springframework.stereotype.Service;

import java.time.Clock;

/**
 * Caso de uso: iniciar sesión con la cuenta de Google.
 *
 * <ol>
 *   <li>Verifica el token con Google.</li>
 *   <li>Busca a la persona por su cuenta de Google: si no está registrada, la app la lleva al registro.</li>
 *   <li>Comprueba que su cuenta pueda usar la aplicación (no desactivada ni bloqueada).</li>
 *   <li>Abre una {@link Sesion} con su primer refresh token y emite el token de acceso.</li>
 * </ol>
 *
 * <p>Cada inicio de sesión abre una sesión nueva, así una persona puede tener sesión en varios dispositivos.
 */
@Service
public class IniciarSesionConGoogleHandler {

    private final VerificadorDeCuentaGoogle verificadorDeCuentaGoogle;
    private final UsuarioRepositorio usuarioRepositorio;
    private final ConsultaDeAcceso consultaDeAcceso;
    private final SesionRepositorio sesionRepositorio;
    private final EmisorDeTokenDeAcceso emisorDeTokenDeAcceso;
    private final PoliticaDeSesion politicaDeSesion;
    private final Clock reloj;

    public IniciarSesionConGoogleHandler(VerificadorDeCuentaGoogle verificadorDeCuentaGoogle,
                                         UsuarioRepositorio usuarioRepositorio, ConsultaDeAcceso consultaDeAcceso,
                                         SesionRepositorio sesionRepositorio,
                                         EmisorDeTokenDeAcceso emisorDeTokenDeAcceso,
                                         PoliticaDeSesion politicaDeSesion, Clock reloj) {
        this.verificadorDeCuentaGoogle = verificadorDeCuentaGoogle;
        this.usuarioRepositorio = usuarioRepositorio;
        this.consultaDeAcceso = consultaDeAcceso;
        this.sesionRepositorio = sesionRepositorio;
        this.emisorDeTokenDeAcceso = emisorDeTokenDeAcceso;
        this.politicaDeSesion = politicaDeSesion;
        this.reloj = reloj;
    }

    @TransaccionEscritura
    public CredencialesDeSesion iniciarSesionConGoogle(IniciarSesionConGoogleCommand command) {
        IdentidadGoogle cuentaGoogle = verificadorDeCuentaGoogle.verificar(command.tokenGoogle());
        Usuario persona = usuarioRepositorio.buscarPorCuentaGoogle(cuentaGoogle.identificador())
                .orElseThrow(CuentaGoogleNoRegistradaException::new);
        boolean puedeOperar = consultaDeAcceso.accesoDe(persona.getId())
                .map(AccesoDeUsuario::puedeOperar)
                .orElse(false);
        if (!puedeOperar) {
            throw new CuentaSinAccesoException();
        }

        SesionId sesionId = SesionId.nuevo();
        TokenDeRenovacion tokenDeRenovacion = TokenDeRenovacion.generarPara(sesionId);
        Sesion sesion = Sesion.iniciar(sesionId, persona.getId(), tokenDeRenovacion.hash(), reloj.instant(),
                politicaDeSesion.duracion());
        sesionRepositorio.guardar(sesion);

        return new CredencialesDeSesion(emisorDeTokenDeAcceso.emitirPara(persona.getId()), tokenDeRenovacion,
                sesion.getVenceEn());
    }
}
