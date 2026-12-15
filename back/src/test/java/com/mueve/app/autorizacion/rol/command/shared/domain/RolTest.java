package com.mueve.app.autorizacion.rol.command.shared.domain;

import com.mueve.app.autorizacion.rol.command.shared.domain.evento.PermisoAgregadoARol;
import com.mueve.app.autorizacion.rol.command.shared.domain.evento.PermisoQuitadoDeRol;
import com.mueve.app.autorizacion.rol.command.shared.domain.evento.RolCreado;
import com.mueve.app.autorizacion.rol.command.shared.domain.exception.RolSinPermisosException;
import com.mueve.app.autorizacion.shared.domain.Permiso;
import com.mueve.app.autorizacion.shared.domain.identificador.RolId;
import com.mueve.app.autorizacion.shared.domain.vo.DescripcionRolVO;
import com.mueve.app.autorizacion.shared.domain.vo.NombreRolVO;
import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Set;

import static com.mueve.app.autorizacion.shared.domain.Permiso.ENVIO_CONSULTAR;
import static com.mueve.app.autorizacion.shared.domain.Permiso.ENVIO_CREAR;
import static com.mueve.app.autorizacion.shared.domain.Permiso.PAGO_CONSULTAR;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RolTest {

    private static final NombreRolVO NOMBRE = NombreRolVO.of("CLIENTE");
    private static final DescripcionRolVO DESCRIPCION = DescripcionRolVO.of("Persona que solicita envíos");

    private static Rol unRolCon(Permiso... permisos) {
        Rol rol = Rol.crear(RolId.nuevo(), NOMBRE, DESCRIPCION, Arrays.asList(permisos));
        rol.extraerEventos();
        return rol;
    }

    @Test
    void seCreaConSusPermisosYEmiteEvento() {
        RolId id = RolId.nuevo();

        Rol rol = Rol.crear(id, NOMBRE, DESCRIPCION, Set.of(ENVIO_CREAR, ENVIO_CONSULTAR));

        assertThat(rol.getPermisos()).containsExactlyInAnyOrder(ENVIO_CREAR, ENVIO_CONSULTAR);
        assertThat(rol.tienePermiso(ENVIO_CREAR)).isTrue();
        assertThat(rol.tienePermiso(PAGO_CONSULTAR)).isFalse();
        assertThat(rol.esNuevo()).isTrue();
        assertThat(rol.extraerEventos())
                .singleElement()
                .isInstanceOfSatisfying(RolCreado.class, evento -> {
                    assertThat(evento.rolId()).isEqualTo(id.valor());
                    assertThat(evento.nombre()).isEqualTo("CLIENTE");
                    assertThat(evento.permisos()).containsExactlyInAnyOrder(ENVIO_CREAR, ENVIO_CONSULTAR);
                });
    }

    @Test
    void noSePuedeCrearSinPermisos() {
        assertThatThrownBy(() -> Rol.crear(RolId.nuevo(), NOMBRE, DESCRIPCION, Set.of()))
                .isInstanceOf(ValorInvalidoException.class);
    }

    @Test
    void noSePuedeCrearConUnPermisoVacio() {
        assertThatThrownBy(() -> Rol.crear(RolId.nuevo(), NOMBRE, DESCRIPCION, Arrays.asList(ENVIO_CREAR, null)))
                .isInstanceOf(ValorInvalidoException.class);
    }

    @Test
    void agregarUnPermisoNuevoEmiteEvento() {
        Rol rol = unRolCon(ENVIO_CREAR);

        rol.agregarPermiso(PAGO_CONSULTAR);

        assertThat(rol.tienePermiso(PAGO_CONSULTAR)).isTrue();
        assertThat(rol.extraerEventos())
                .singleElement()
                .isInstanceOfSatisfying(PermisoAgregadoARol.class,
                        evento -> assertThat(evento.permiso()).isEqualTo(PAGO_CONSULTAR));
    }

    @Test
    void agregarUnPermisoQueYaTieneNoCambiaNada() {
        Rol rol = unRolCon(ENVIO_CREAR);

        rol.agregarPermiso(ENVIO_CREAR);

        assertThat(rol.getPermisos()).containsExactly(ENVIO_CREAR);
        assertThat(rol.extraerEventos()).isEmpty();
    }

    @Test
    void quitarUnPermisoEmiteEvento() {
        Rol rol = unRolCon(ENVIO_CREAR, ENVIO_CONSULTAR);

        rol.quitarPermiso(ENVIO_CREAR);

        assertThat(rol.getPermisos()).containsExactly(ENVIO_CONSULTAR);
        assertThat(rol.extraerEventos())
                .singleElement()
                .isInstanceOfSatisfying(PermisoQuitadoDeRol.class,
                        evento -> assertThat(evento.permiso()).isEqualTo(ENVIO_CREAR));
    }

    @Test
    void quitarUnPermisoQueNoTieneNoCambiaNada() {
        Rol rol = unRolCon(ENVIO_CREAR);

        rol.quitarPermiso(PAGO_CONSULTAR);

        assertThat(rol.getPermisos()).containsExactly(ENVIO_CREAR);
        assertThat(rol.extraerEventos()).isEmpty();
    }

    @Test
    void noSePuedeQuitarElUltimoPermiso() {
        Rol rol = unRolCon(ENVIO_CREAR);

        assertThatThrownBy(() -> rol.quitarPermiso(ENVIO_CREAR)).isInstanceOf(RolSinPermisosException.class);
        assertThat(rol.getPermisos()).containsExactly(ENVIO_CREAR);
    }

    @Test
    void losPermisosExpuestosNoSePuedenModificarDesdeFuera() {
        Rol rol = unRolCon(ENVIO_CREAR);

        assertThatThrownBy(() -> rol.getPermisos().add(PAGO_CONSULTAR))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void cambiarLaDescripcion() {
        Rol rol = unRolCon(ENVIO_CREAR);
        DescripcionRolVO nueva = DescripcionRolVO.of("Persona que solicita y paga envíos");

        rol.cambiarDescripcion(nueva);

        assertThat(rol.getDescripcion()).isEqualTo(nueva);
    }

    @Test
    void reconstituirExigeVersionYNoEmiteEventos() {
        Rol rol = Rol.reconstituir(RolId.nuevo(), 3L, NOMBRE, DESCRIPCION, Set.of(ENVIO_CREAR));

        assertThat(rol.getVersion()).isEqualTo(3L);
        assertThat(rol.extraerEventos()).isEmpty();
        assertThatThrownBy(() -> Rol.reconstituir(RolId.nuevo(), null, NOMBRE, DESCRIPCION, Set.of(ENVIO_CREAR)))
                .isInstanceOf(ValorInvalidoException.class);
    }
}
