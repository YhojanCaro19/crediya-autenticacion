package co.com.crediya.autenticacion.application;

import co.com.crediya.autenticacion.TestData;
import co.com.crediya.autenticacion.application.usecase.ConsultarUsuariosService;
import co.com.crediya.autenticacion.domain.port.out.UsuarioRepositoryPort;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class ConsultarUsuariosServiceTest {

    private final UsuarioRepositoryPort repository = mock(UsuarioRepositoryPort.class);
    private final ConsultarUsuariosService service = new ConsultarUsuariosService(repository);

    @Test
    void normalizaYEliminaDuplicados() {
        when(repository.buscarPorCorreos(List.of("juan.perez@correo.com")))
                .thenReturn(Flux.just(TestData.usuarioGuardado()));

        StepVerifier.create(service.consultarPorCorreos(List.of("Juan.Perez@correo.com", "juan.perez@correo.com ")))
                .expectNextCount(1)
                .verifyComplete();
    }

    @Test
    void listaVaciaNoConsultaLaBaseDeDatos() {
        StepVerifier.create(service.consultarPorCorreos(List.of())).verifyComplete();
        StepVerifier.create(service.consultarPorCorreos(null)).verifyComplete();
        verifyNoInteractions(repository);
    }
}
