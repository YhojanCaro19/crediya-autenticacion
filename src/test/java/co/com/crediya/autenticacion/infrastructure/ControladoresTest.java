package co.com.crediya.autenticacion.infrastructure;

import co.com.crediya.autenticacion.TestData;
import co.com.crediya.autenticacion.domain.exception.AccesoDenegadoException;
import co.com.crediya.autenticacion.domain.exception.CredencialesInvalidasException;
import co.com.crediya.autenticacion.domain.exception.RecursoDuplicadoException;
import co.com.crediya.autenticacion.domain.exception.ValidacionException;
import co.com.crediya.autenticacion.domain.model.Rol;
import co.com.crediya.autenticacion.domain.model.Token;
import co.com.crediya.autenticacion.domain.port.in.ConsultarUsuariosUseCase;
import co.com.crediya.autenticacion.domain.port.in.IniciarSesionUseCase;
import co.com.crediya.autenticacion.domain.port.in.RegistrarUsuarioUseCase;
import co.com.crediya.autenticacion.infrastructure.adapter.in.web.LoginController;
import co.com.crediya.autenticacion.infrastructure.adapter.in.web.ManejadorGlobalExcepciones;
import co.com.crediya.autenticacion.infrastructure.adapter.in.web.UsuarioController;
import co.com.crediya.autenticacion.infrastructure.adapter.in.web.dto.LoginRequest;
import co.com.crediya.autenticacion.infrastructure.adapter.in.web.dto.RegistrarUsuarioRequest;
import co.com.crediya.autenticacion.infrastructure.security.UsuarioAutenticado;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.transaction.reactive.TransactionalOperator;
import org.springframework.web.server.ServerWebInputException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ControladoresTest {

    private final RegistrarUsuarioUseCase registrar = mock(RegistrarUsuarioUseCase.class);
    private final ConsultarUsuariosUseCase consultar = mock(ConsultarUsuariosUseCase.class);
    private final IniciarSesionUseCase login = mock(IniciarSesionUseCase.class);
    private final TransactionalOperator transaccion = mock(TransactionalOperator.class);

    @Test
    @SuppressWarnings("unchecked")
    void registraUsuarioDentroDeUnaTransaccion() {
        when(transaccion.transactional(any(Mono.class))).thenAnswer(inv -> inv.getArgument(0));
        when(registrar.registrar(any(), eq(Rol.ADMIN))).thenReturn(Mono.just(TestData.usuarioGuardado()));
        var controller = new UsuarioController(registrar, consultar, transaccion);
        var request = new RegistrarUsuarioRequest("Juan", "Perez", null, null, null, "juan.perez@correo.com",
                "1037654321", new BigDecimal("3500000"), "ClaveSegura1*", Rol.CLIENTE);

        StepVerifier.create(controller.registrar(request, new UsuarioAutenticado("admin@crediya.com", "1", Rol.ADMIN)))
                .expectNextMatches(r -> r.id() == 1L && r.rol() == Rol.CLIENTE)
                .verifyComplete();
    }

    @Test
    void consultaUsuariosPorCorreo() {
        when(consultar.consultarPorCorreos(List.of("juan.perez@correo.com")))
                .thenReturn(Flux.just(TestData.usuarioGuardado()));
        var controller = new UsuarioController(registrar, consultar, transaccion);

        StepVerifier.create(controller.consultarPorCorreos(List.of("juan.perez@correo.com")))
                .expectNextMatches(r -> r.salarioBase().compareTo(new BigDecimal("3500000")) == 0)
                .verifyComplete();
    }

    @Test
    void loginDevuelveTokenBearer() {
        when(login.iniciarSesion("a@b.co", "clave")).thenReturn(Mono.just(new Token("jwt", 3600)));
        var controller = new LoginController(login);

        StepVerifier.create(controller.iniciarSesion(new LoginRequest("a@b.co", "clave")))
                .expectNextMatches(r -> r.tipo().equals("Bearer") && r.token().equals("jwt"))
                .verifyComplete();
    }

    @Test
    void manejadorTraduceCadaExcepcionAlCodigoHttpCorrecto() {
        var manejador = new ManejadorGlobalExcepciones();
        var request = MockServerHttpRequest.post("/api/v1/usuarios").build();

        assertThat(manejador.validacion(new ValidacionException(List.of("x")), request).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(manejador.entradaInvalida(new ServerWebInputException("json"), request).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(manejador.credenciales(new CredencialesInvalidasException(), request).getStatusCode())
                .isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(manejador.accesoDenegado(new AccesoDenegadoException("no"), request).getStatusCode())
                .isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(manejador.duplicado(new RecursoDuplicadoException("dup"), request).getStatusCode())
                .isEqualTo(HttpStatus.CONFLICT);
        assertThat(manejador.integridad(new DataIntegrityViolationException("uk"), request).getStatusCode())
                .isEqualTo(HttpStatus.CONFLICT);
        var interno = manejador.inesperado(new IllegalStateException("detalle secreto"), request);
        assertThat(interno.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(interno.getBody().mensaje()).doesNotContain("detalle secreto");
    }
}
