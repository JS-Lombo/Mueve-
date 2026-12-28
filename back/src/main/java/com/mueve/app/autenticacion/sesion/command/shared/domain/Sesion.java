package com.mueve.app.autenticacion.sesion.command.shared.domain;

import com.mueve.app.autenticacion.sesion.command.shared.domain.evento.SesionCerrada;
import com.mueve.app.autenticacion.sesion.command.shared.domain.evento.SesionIniciada;
import com.mueve.app.autenticacion.sesion.command.shared.domain.evento.SesionRenovada;
import com.mueve.app.autenticacion.sesion.command.shared.domain.exception.SesionNoVigenteException;
import com.mueve.app.autenticacion.shared.domain.vo.HashTokenDeRenovacionVO;
import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import com.mueve.app.shared.domain.modelo.RaizDeAgregado;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

import static com.mueve.app.shared.domain.vo.Valores.requerido;

/**
 * Sesión de una persona en un dispositivo: le permite pedir nuevos tokens de acceso con su refresh token
 * sin volver a iniciar sesión.
 *
 * <ul>
 *   <li><b>Rotación:</b> cada renovación reemplaza el refresh token. Solo vale el último; de los anteriores
 *       no se guarda nada.</li>
 *   <li><b>Detección de reutilización:</b> si llega un token de esta sesión que no es el vigente, alguien
 *       más lo tiene (robo o copia del dispositivo). La sesión se cierra para los dos y la persona vuelve a
 *       iniciar sesión.</li>
 *   <li><b>Vencimiento deslizante:</b> cada renovación extiende el vencimiento; una sesión que no se usa
 *       durante todo ese plazo vence.</li>
 * </ul>
 *
 * <p>Invariantes: vence después de iniciarse, y tiene fecha de cierre si y solo si tiene motivo de cierre.
 */
public final class Sesion extends RaizDeAgregado {

    private final SesionId id;
    private final UsuarioId usuarioId;
    private HashTokenDeRenovacionVO hashTokenVigente;
    private final Instant iniciadaEn;
    private Instant renovadaEn;
    private Instant venceEn;
    private Instant cerradaEn;
    private MotivoDeCierreDeSesion motivoDeCierre;

    private Sesion(SesionId id, Long version, UsuarioId usuarioId, HashTokenDeRenovacionVO hashTokenVigente,
                   Instant iniciadaEn, Instant renovadaEn, Instant venceEn, Instant cerradaEn,
                   MotivoDeCierreDeSesion motivoDeCierre) {
        super(version);
        this.id = requerido("id", id);
        this.usuarioId = requerido("usuarioId", usuarioId);
        this.hashTokenVigente = requerido("hashTokenVigente", hashTokenVigente);
        this.iniciadaEn = requerido("iniciadaEn", iniciadaEn);
        this.renovadaEn = requerido("renovadaEn", renovadaEn);
        this.venceEn = requerido("venceEn", venceEn);
        if (!venceEn.isAfter(iniciadaEn)) {
            throw new ValorInvalidoException("venceEn", "debe ser posterior al inicio de la sesión");
        }
        if ((cerradaEn == null) != (motivoDeCierre == null)) {
            throw new ValorInvalidoException("motivoDeCierre", "es obligatorio solo cuando la sesión está cerrada");
        }
        this.cerradaEn = cerradaEn;
        this.motivoDeCierre = motivoDeCierre;
    }

    /**
     * Inicia la sesión de una persona con el hash de su primer refresh token.
     *
     * @param duracion cuánto vale la sesión si no se renueva
     */
    public static Sesion iniciar(SesionId id, UsuarioId usuarioId, HashTokenDeRenovacionVO hashToken,
                                 Instant ahora, Duration duracion) {
        requerido("ahora", ahora);
        Sesion sesion = new Sesion(id, null, usuarioId, hashToken, ahora, ahora, ahora.plus(positiva(duracion)),
                null, null);
        sesion.registrarEvento(new SesionIniciada(id.valor(), usuarioId.valor(), sesion.venceEn, ahora));
        return sesion;
    }

    /** Reconstruye una sesión existente (desde persistencia). No genera eventos. */
    public static Sesion reconstituir(SesionId id, Long version, UsuarioId usuarioId,
                                      HashTokenDeRenovacionVO hashTokenVigente, Instant iniciadaEn,
                                      Instant renovadaEn, Instant venceEn, Instant cerradaEn,
                                      MotivoDeCierreDeSesion motivoDeCierre) {
        return new Sesion(id, requerido("version", version), usuarioId, hashTokenVigente, iniciadaEn, renovadaEn,
                venceEn, cerradaEn, motivoDeCierre);
    }

    /**
     * Cambia el refresh token por uno nuevo y extiende el vencimiento.
     *
     * @param hashPresentado hash del token que envió la app
     * @param hashNuevo      hash del token que se le entregará
     * @return {@link ResultadoDeRenovacion#RENOVADA} si el token era el vigente;
     *         {@link ResultadoDeRenovacion#RECHAZADA_POR_REUTILIZACION} si ya había sido rotado (la sesión queda cerrada)
     * @throws SesionNoVigenteException si la sesión venció o ya estaba cerrada
     */
    public ResultadoDeRenovacion renovar(HashTokenDeRenovacionVO hashPresentado, HashTokenDeRenovacionVO hashNuevo,
                                         Instant ahora, Duration duracion) {
        requerido("hashPresentado", hashPresentado);
        requerido("hashNuevo", hashNuevo);
        requerido("ahora", ahora);
        positiva(duracion);
        if (!estaVigente(ahora)) {
            throw new SesionNoVigenteException();
        }
        if (!hashTokenVigente.equals(hashPresentado)) {
            cerrar(MotivoDeCierreDeSesion.TOKEN_REUTILIZADO, ahora);
            return ResultadoDeRenovacion.RECHAZADA_POR_REUTILIZACION;
        }
        this.hashTokenVigente = hashNuevo;
        this.renovadaEn = ahora;
        this.venceEn = ahora.plus(duracion);
        registrarEvento(new SesionRenovada(id.valor(), venceEn, ahora));
        return ResultadoDeRenovacion.RENOVADA;
    }

    /**
     * La persona cierra sesión con su refresh token vigente. Si la sesión ya estaba cerrada, o el token no es el
     * vigente (no prueba que quien pide el cierre tenga la sesión), no cambia nada.
     *
     * @return si la sesión quedó cerrada por este pedido
     */
    public boolean cerrarPorLaPersona(HashTokenDeRenovacionVO hashPresentado, Instant ahora) {
        requerido("hashPresentado", hashPresentado);
        requerido("ahora", ahora);
        if (cerradaEn != null || !hashTokenVigente.equals(hashPresentado)) {
            return false;
        }
        cerrar(MotivoDeCierreDeSesion.CERRADA_POR_LA_PERSONA, ahora);
        return true;
    }

    /** No está cerrada y todavía no venció. */
    public boolean estaVigente(Instant ahora) {
        requerido("ahora", ahora);
        return cerradaEn == null && ahora.isBefore(venceEn);
    }

    private void cerrar(MotivoDeCierreDeSesion motivo, Instant ahora) {
        this.cerradaEn = ahora;
        this.motivoDeCierre = motivo;
        registrarEvento(new SesionCerrada(id.valor(), usuarioId.valor(), motivo, ahora));
    }

    private static Duration positiva(Duration duracion) {
        requerido("duracion", duracion);
        if (duracion.isNegative() || duracion.isZero()) {
            throw new ValorInvalidoException("duracion", "debe ser positiva");
        }
        return duracion;
    }

    public SesionId getId() {
        return id;
    }

    public UsuarioId getUsuarioId() {
        return usuarioId;
    }

    public HashTokenDeRenovacionVO getHashTokenVigente() {
        return hashTokenVigente;
    }

    public Instant getIniciadaEn() {
        return iniciadaEn;
    }

    public Instant getRenovadaEn() {
        return renovadaEn;
    }

    public Instant getVenceEn() {
        return venceEn;
    }

    public Optional<Instant> getCerradaEn() {
        return Optional.ofNullable(cerradaEn);
    }

    public Optional<MotivoDeCierreDeSesion> getMotivoDeCierre() {
        return Optional.ofNullable(motivoDeCierre);
    }
}
