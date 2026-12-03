package co.com.crediya.autenticacion.infrastructure;

import co.com.crediya.autenticacion.TestData;
import co.com.crediya.autenticacion.infrastructure.security.JwtAutenticacionFilter;
import co.com.crediya.autenticacion.infrastructure.security.JwtProveedor;
import co.com.crediya.autenticacion.infrastructure.security.UsuarioAutenticado;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

class JwtAutenticacionFilterTest {

    private final JwtProveedor proveedor = new JwtProveedor(JwtProveedorTest.SECRETO, 60);
    private final JwtAutenticacionFilter filtro = new JwtAutenticacionFilter(proveedor);

    @Test
    void dejaAlUsuarioEnElContextoConTokenValido() {
        String token = proveedor.generar(TestData.usuarioGuardado()).valor();
        var exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/api/v1/usuarios")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token));
        AtomicReference<Authentication> capturada = new AtomicReference<>();
        WebFilterChain cadena = ex -> ReactiveSecurityContextHolder.getContext()
                .map(SecurityContext::getAuthentication)
                .doOnNext(capturada::set)
                .then();

        StepVerifier.create(filtro.filter(exchange, cadena)).verifyComplete();

        assertThat(capturada.get()).isNotNull();
        assertThat(((UsuarioAutenticado) capturada.get().getPrincipal()).correo()).isEqualTo("juan.perez@correo.com");
        assertThat(capturada.get().getAuthorities()).extracting("authority").containsExactly("ROLE_CLIENTE");
    }

    @Test
    void sinTokenOTokenInvalidoNoAutentica() {
        AtomicReference<Boolean> llamado = new AtomicReference<>(false);
        WebFilterChain cadena = ex -> {
            llamado.set(true);
            return Mono.empty();
        };
        var sinHeader = MockServerWebExchange.from(MockServerHttpRequest.get("/x"));
        var invalido = MockServerWebExchange.from(MockServerHttpRequest.get("/x")
                .header(HttpHeaders.AUTHORIZATION, "Bearer basura"));

        StepVerifier.create(filtro.filter(sinHeader, cadena)).verifyComplete();
        StepVerifier.create(filtro.filter(invalido, cadena)).verifyComplete();
        assertThat(llamado.get()).isTrue();
    }
}
