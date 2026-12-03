package co.com.crediya.autenticacion.domain;

import co.com.crediya.autenticacion.TestData;
import co.com.crediya.autenticacion.domain.exception.ValidacionException;
import co.com.crediya.autenticacion.domain.model.Usuario;
import co.com.crediya.autenticacion.domain.model.UsuarioValidador;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UsuarioValidadorTest {

    @Test
    void aceptaUnUsuarioValido() {
        assertThatCode(() -> UsuarioValidador.validar(TestData.usuarioValido())).doesNotThrowAnyException();
    }

    @Test
    void rechazaCamposObligatoriosVacios() {
        Usuario vacio = new Usuario(null, " ", null, null, null, null, "", null, null, null, null);

        assertThatThrownBy(() -> UsuarioValidador.validar(vacio))
                .isInstanceOf(ValidacionException.class)
                .satisfies(e -> assertThat(((ValidacionException) e).getErrores()).contains(
                        "El campo nombres es obligatorio",
                        "El campo apellidos es obligatorio",
                        "El campo correo_electronico es obligatorio",
                        "El campo salario_base es obligatorio"));
    }

    @Test
    void rechazaSalarioFueraDeRango() {
        Usuario mayor = conSalario(new BigDecimal("15000001"));
        Usuario negativo = conSalario(new BigDecimal("-1"));

        assertThatThrownBy(() -> UsuarioValidador.validar(mayor)).isInstanceOf(ValidacionException.class);
        assertThatThrownBy(() -> UsuarioValidador.validar(negativo)).isInstanceOf(ValidacionException.class);
    }

    @Test
    void aceptaLosLimitesDelSalario() {
        assertThatCode(() -> UsuarioValidador.validar(conSalario(BigDecimal.ZERO))).doesNotThrowAnyException();
        assertThatCode(() -> UsuarioValidador.validar(conSalario(new BigDecimal("15000000"))))
                .doesNotThrowAnyException();
    }

    @Test
    void rechazaFormatosInvalidos() {
        Usuario u = TestData.usuarioValido();
        Usuario invalido = new Usuario(null, u.nombres(), u.apellidos(), LocalDate.now().plusDays(1),
                u.direccion(), "abc", "correo-sin-arroba", "1-2", u.salarioBase(), "corta", u.rol());

        assertThatThrownBy(() -> UsuarioValidador.validar(invalido))
                .isInstanceOf(ValidacionException.class)
                .satisfies(e -> assertThat(((ValidacionException) e).getErrores()).hasSize(5));
    }

    private Usuario conSalario(BigDecimal salario) {
        Usuario u = TestData.usuarioValido();
        return new Usuario(null, u.nombres(), u.apellidos(), u.fechaNacimiento(), u.direccion(), u.telefono(),
                u.correoElectronico(), u.documentoIdentidad(), salario, u.clave(), u.rol());
    }
}
