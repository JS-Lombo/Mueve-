package com.mueve.app.autenticacion.sesion.command.renovarsesion;

import com.mueve.app.autenticacion.sesion.command.shared.domain.CredencialesDeSesion;
import com.mueve.app.autenticacion.sesion.command.shared.domain.PoliticaDeSesion;
import com.mueve.app.autenticacion.sesion.command.shared.domain.ResultadoDeRenovacion;
import com.mueve.app.autenticacion.sesion.command.shared.domain.Sesion;
import com.mueve.app.autenticacion.sesion.command.shared.domain.SesionRepositorio;
import com.mueve.app.autenticacion.sesion.command.shared.domain.TokenDeRenovacion;
import com.mueve.app.autenticacion.shared.domain.exception.CuentaSinAccesoException;
import com.mueve.app.autenticacion.shared.domain.token.EmisorDeTokenDeAcceso;
import com.mueve.app.shared.domain.acceso.AccesoDeUsuario;
import com.mueve.app.shared.domain.acceso.ConsultaDeAcceso;
import com.mueve.app.shared.infrastructure.persistence.escritura.TransaccionEscritura;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.util.Optional;

/**
 * Caso de uso: renovar una sesión con su refresh token.
 *
 * <p>El token presentado se cambia por uno nuevo (rotación) y la sesión vuelve a valer el plazo completo. Si el
 * token ya había sido rotado, alguien más lo tiene: la sesión se cierra y la persona tiene que volver a iniciar
 * sesión. Ese cierre tiene que quedar guardado, por eso el rechazo se devuelve como resultado vacío y no como
 * excepción (que desharía la transacción); el controlador lo convierte en error después de confirmarla.
 *
 * <p>También se comprueba que la cuenta siga pudiendo usar la aplicación: una cuenta bloqueada no renueva.
 */
@Service
public class RenovarSesionHandler {

    private final SesionRepositorio sesionRepositorio;
    private final ConsultaDeAcceso consultaDeAcceso;
    private final EmisorDeTokenDeAcceso emisorDeTokenDeAcceso;
    private final PoliticaDeSesion politicaDeSesion;
    private final Clock reloj;

    public RenovarSesionHandler(SesionRepositorio sesionRepositorio, ConsultaDeAcceso consultaDeAcceso,
                                EmisorDeTokenDeAcceso emisorDeTokenDeAcceso, PoliticaDeSesion politicaDeSesion,
                                Clock reloj) {
        this.sesionRepositorio = sesionRepositorio;
        this.consultaDeAcceso = consultaDeAcceso;
        this.emisorDeTokenDeAcceso = emisorDeTokenDeAcceso;
        this.politicaDeSesion = politicaDeSesion;
        this.reloj = reloj;
    }

    /**
     * @return las credenciales nuevas, o vacío si el token no corresponde a ninguna sesión o ya había sido usado
     * @throws com.mueve.app.autenticacion.sesion.command.shared.domain.exception.SesionNoVigenteException si la
     *         sesión venció o fue cerrada
     * @throws CuentaSinAccesoException si la cuenta está desactivada o bloqueada
     */
    @TransaccionEscritura
    public Optional<CredencialesDeSesion> renovarSesion(RenovarSesionCommand command) {
        Optional<TokenDeRenovacion> presentado = TokenDeRenovacion.leer(command.refreshToken());
        if (presentado.isEmpty()) {
            return Optional.empty();
        }
        Optional<Sesion> encontrada = sesionRepositorio.buscarPorId(presentado.get().sesionId());
        if (encontrada.isEmpty()) {
            return Optional.empty();
        }
        Sesion sesion = encontrada.get();
        Instant ahora = reloj.instant();
        TokenDeRenovacion nuevo = TokenDeRenovacion.generarPara(sesion.getId());

        ResultadoDeRenovacion resultado = sesion.renovar(presentado.get().hash(), nuevo.hash(), ahora,
                politicaDeSesion.duracion());
        if (resultado == ResultadoDeRenovacion.RECHAZADA_POR_REUTILIZACION) {
            sesionRepositorio.guardar(sesion);
            return Optional.empty();
        }
        boolean puedeOperar = consultaDeAcceso.accesoDe(sesion.getUsuarioId())
                .map(AccesoDeUsuario::puedeOperar)
                .orElse(false);
        if (!puedeOperar) {
            throw new CuentaSinAccesoException();
        }
        sesionRepositorio.guardar(sesion);
        return Optional.of(new CredencialesDeSesion(emisorDeTokenDeAcceso.emitirPara(sesion.getUsuarioId()), nuevo,
                sesion.getVenceEn()));
    }
}
