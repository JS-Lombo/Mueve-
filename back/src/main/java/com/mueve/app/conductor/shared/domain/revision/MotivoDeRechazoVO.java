package com.mueve.app.conductor.shared.domain.revision;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import com.mueve.app.shared.domain.vo.Valores;
import lombok.EqualsAndHashCode;

import java.util.Optional;

/**
 * Motivo por el que se rechaza un documento: una causa y un detalle para la persona, obligatorio si la causa es
 * {@link CausaDeRechazo#OTRA}.
 */
@EqualsAndHashCode
public final class MotivoDeRechazoVO {

    public static final int MIN = 5;
    public static final int MAX = 255;

    private final CausaDeRechazo causa;
    private final String detalle;

    private MotivoDeRechazoVO(CausaDeRechazo causa, String detalle) {
        this.causa = Valores.requerido("causaDeRechazo", causa);
        boolean sinDetalle = detalle == null || detalle.isBlank();
        if (sinDetalle && causa == CausaDeRechazo.OTRA) {
            throw new ValorInvalidoException("detalleDeRechazo", "es obligatorio cuando la causa es OTRA");
        }
        this.detalle = sinDetalle ? null : Valores.texto("detalleDeRechazo", detalle, MIN, MAX);
    }

    public static MotivoDeRechazoVO of(CausaDeRechazo causa, String detalle) {
        return new MotivoDeRechazoVO(causa, detalle);
    }

    public static MotivoDeRechazoVO por(CausaDeRechazo causa) {
        return new MotivoDeRechazoVO(causa, null);
    }

    public CausaDeRechazo getCausa() {
        return causa;
    }

    public Optional<String> getDetalle() {
        return Optional.ofNullable(detalle);
    }
}
