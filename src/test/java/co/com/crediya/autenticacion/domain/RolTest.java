package co.com.crediya.autenticacion.domain;

import co.com.crediya.autenticacion.domain.model.Rol;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RolTest {

    @Test
    void convierteDesdeId() {
        assertThat(Rol.desdeId(1)).isEqualTo(Rol.ADMIN);
        assertThat(Rol.desdeId(3)).isEqualTo(Rol.CLIENTE);
        assertThatThrownBy(() -> Rol.desdeId(99)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void permisosDeRegistro() {
        assertThat(Rol.ADMIN.puedeRegistrar(Rol.ASESOR)).isTrue();
        assertThat(Rol.ASESOR.puedeRegistrar(Rol.CLIENTE)).isTrue();
        assertThat(Rol.ASESOR.puedeRegistrar(Rol.ADMIN)).isFalse();
        assertThat(Rol.CLIENTE.puedeRegistrar(Rol.CLIENTE)).isFalse();
    }
}
