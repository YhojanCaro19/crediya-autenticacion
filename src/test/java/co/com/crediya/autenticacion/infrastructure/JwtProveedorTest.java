package co.com.crediya.autenticacion.infrastructure;

import co.com.crediya.autenticacion.TestData;
import co.com.crediya.autenticacion.domain.model.Rol;
import co.com.crediya.autenticacion.domain.model.Token;
import co.com.crediya.autenticacion.infrastructure.security.JwtProveedor;
import co.com.crediya.autenticacion.infrastructure.security.UsuarioAutenticado;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class JwtProveedorTest {

    static final String SECRETO = "Y3JlZGl5YS1jbGF2ZS1zZWNyZXRhLXBhcmEtZmlybWFyLWxvcy10b2tlbnMtand0LTIwMjY=";
    private final JwtProveedor proveedor = new JwtProveedor(SECRETO, 60);

    @Test
    void generaYValidaUnToken() {
        Token token = proveedor.generar(TestData.usuarioGuardado());

        Optional<UsuarioAutenticado> usuario = proveedor.validar(token.valor());

        assertThat(token.expiraEnSegundos()).isEqualTo(3600);
        assertThat(usuario).isPresent();
        assertThat(usuario.get().correo()).isEqualTo("juan.perez@correo.com");
        assertThat(usuario.get().documento()).isEqualTo("1037654321");
        assertThat(usuario.get().rol()).isEqualTo(Rol.CLIENTE);
    }

    @Test
    void rechazaTokensAlteradosOFirmadosConOtraLlave() {
        JwtProveedor otro = new JwtProveedor(
                "b3RyYS1jbGF2ZS1kaWZlcmVudGUtcGFyYS1wcm9iYXItcXVlLWVsLXRva2VuLWZhbGxlLTEyMw==", 60);
        String ajeno = otro.generar(TestData.usuarioGuardado()).valor();

        assertThat(proveedor.validar(ajeno)).isEmpty();
        assertThat(proveedor.validar("no-es-un-jwt")).isEmpty();
    }

    @Test
    void rechazaTokensExpirados() {
        JwtProveedor expirado = new JwtProveedor(SECRETO, -1);
        String token = expirado.generar(TestData.usuarioGuardado()).valor();

        assertThat(proveedor.validar(token)).isEmpty();
    }
}
