package co.com.crediya.autenticacion.application;

import co.com.crediya.autenticacion.TestData;
import co.com.crediya.autenticacion.application.usecase.IniciarSesionService;
import co.com.crediya.autenticacion.domain.exception.CredencialesInvalidasException;
import co.com.crediya.autenticacion.domain.exception.ValidacionException;
import co.com.crediya.autenticacion.domain.model.Token;
import co.com.crediya.autenticacion.domain.port.out.CifradoClavePort;
import co.com.crediya.autenticacion.domain.port.out.GeneradorTokenPort;
import co.com.crediya.autenticacion.domain.port.out.UsuarioRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IniciarSesionServiceTest {

    @Mock
    private UsuarioRepositoryPort repository;
    @Mock
    private CifradoClavePort cifrado;
    @Mock
    private GeneradorTokenPort generadorToken;

    private IniciarSesionService service;

    @BeforeEach
    void setUp() {
        service = new IniciarSesionService(repository, cifrado, generadorToken);
    }

    @Test
    void generaTokenConCredencialesCorrectas() {
        var usuario = TestData.usuarioGuardado();
        when(repository.buscarPorCorreo("juan.perez@correo.com")).thenReturn(Mono.just(usuario));
        when(cifrado.coincide("ClaveSegura1*", "$2a$hash")).thenReturn(true);
        when(generadorToken.generar(usuario)).thenReturn(new Token("jwt", 3600));

        StepVerifier.create(service.iniciarSesion(" Juan.Perez@correo.com ", "ClaveSegura1*"))
                .expectNextMatches(token -> token.valor().equals("jwt"))
                .verifyComplete();
    }

    @Test
    void fallaConClaveIncorrecta() {
        when(repository.buscarPorCorreo("juan.perez@correo.com")).thenReturn(Mono.just(TestData.usuarioGuardado()));
        when(cifrado.coincide("mala", "$2a$hash")).thenReturn(false);

        StepVerifier.create(service.iniciarSesion("juan.perez@correo.com", "mala"))
                .expectError(CredencialesInvalidasException.class)
                .verify();
    }

    @Test
    void fallaSiElCorreoNoExiste() {
        when(repository.buscarPorCorreo("no@existe.com")).thenReturn(Mono.empty());

        StepVerifier.create(service.iniciarSesion("no@existe.com", "clave"))
                .expectError(CredencialesInvalidasException.class)
                .verify();
    }

    @Test
    void fallaSiFaltanDatos() {
        StepVerifier.create(service.iniciarSesion(" ", null))
                .expectError(ValidacionException.class)
                .verify();
    }
}
