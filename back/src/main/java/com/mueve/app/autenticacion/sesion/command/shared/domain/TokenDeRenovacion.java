package com.mueve.app.autenticacion.sesion.command.shared.domain;

import com.mueve.app.autenticacion.shared.domain.vo.HashTokenDeRenovacionVO;
import com.mueve.app.shared.domain.vo.Valores;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Refresh token que recibe la app: {@code <sesionId>.<secreto>}. El secreto son 32 bytes aleatorios
 * (base64url) y del servidor solo se guarda su {@link #hash() hash}; el valor completo existe únicamente en
 * la respuesta que lo entrega y en el almacenamiento seguro del celular.
 *
 * <p>Incluir la sesión permite encontrarla sin buscar por hash y detectar la reutilización de un token ya
 * rotado: llega una sesión conocida con un secreto que ya no es el vigente.
 */
public final class TokenDeRenovacion {

    private static final SecureRandom ALEATORIO = new SecureRandom();
    private static final int BYTES_DEL_SECRETO = 32;
    private static final Pattern SECRETO = Pattern.compile("^[A-Za-z0-9_-]{43}$");
    private static final char SEPARADOR = '.';

    private final SesionId sesionId;
    private final String secreto;

    private TokenDeRenovacion(SesionId sesionId, String secreto) {
        this.sesionId = Valores.requerido("sesionId", sesionId);
        this.secreto = secreto;
    }

    /** Genera un token nuevo, imposible de adivinar, para la sesión. */
    public static TokenDeRenovacion generarPara(SesionId sesionId) {
        byte[] bytes = new byte[BYTES_DEL_SECRETO];
        ALEATORIO.nextBytes(bytes);
        return new TokenDeRenovacion(sesionId, Base64.getUrlEncoder().withoutPadding().encodeToString(bytes));
    }

    /** Interpreta el valor que envía la app. Vacío si no tiene el formato de un refresh token de Mueve. */
    public static Optional<TokenDeRenovacion> leer(String valor) {
        if (valor == null) {
            return Optional.empty();
        }
        int separador = valor.indexOf(SEPARADOR);
        if (separador < 0) {
            return Optional.empty();
        }
        String secreto = valor.substring(separador + 1);
        if (!SECRETO.matcher(secreto).matches()) {
            return Optional.empty();
        }
        try {
            return Optional.of(new TokenDeRenovacion(SesionId.of(UUID.fromString(valor.substring(0, separador))), secreto));
        } catch (IllegalArgumentException sesionInvalida) {
            return Optional.empty();
        }
    }

    public SesionId sesionId() {
        return sesionId;
    }

    /** Lo que se entrega a la app. */
    public String valor() {
        return sesionId.valor() + String.valueOf(SEPARADOR) + secreto;
    }

    /** Lo que se guarda: SHA-256 del secreto. */
    public HashTokenDeRenovacionVO hash() {
        try {
            byte[] huella = MessageDigest.getInstance("SHA-256").digest(secreto.getBytes(StandardCharsets.US_ASCII));
            return HashTokenDeRenovacionVO.of(HexFormat.of().formatHex(huella));
        } catch (NoSuchAlgorithmException sinSha256) {
            throw new IllegalStateException("La JVM no ofrece SHA-256", sinSha256);
        }
    }

    /** Nunca muestra el secreto. */
    @Override
    public String toString() {
        return "TokenDeRenovacion[sesion=" + sesionId + "]";
    }
}
