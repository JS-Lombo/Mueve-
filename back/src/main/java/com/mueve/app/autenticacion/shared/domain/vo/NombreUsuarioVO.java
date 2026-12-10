package com.mueve.app.autenticacion.shared.domain.vo;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import com.mueve.app.shared.domain.vo.Valores;
import lombok.EqualsAndHashCode;

import java.util.regex.Pattern;

/**
 * Nombre de un usuario. Value Object de dominio puro: no conoce JPA ni Spring.
 * La conversión a columna la hace el adaptador de persistencia (mapper), no el modelo.
 */
@EqualsAndHashCode
public final class NombreUsuarioVO {

    public static final int MIN = 2;
    public static final int MAX = 50;
    private static final String CAMPO = "nombre";

    private static final Pattern PATRON = Pattern.compile("^[\\p{L}][\\p{L}\\s'.-]*$");

    private final String valor;

    private NombreUsuarioVO(String raw) {
        String v = Valores.texto(CAMPO, raw, MIN, MAX);
        if (!PATRON.matcher(v).matches()) {
            throw new ValorInvalidoException(CAMPO, "solo admite letras, espacios, apóstrofes, puntos y guiones");
        }
        this.valor = v;
    }

    public static NombreUsuarioVO of(String raw) {
        return new NombreUsuarioVO(raw);
    }

    public String getValor() {
        return valor;
    }

    @Override
    public String toString() {
        return valor;
    }
}
