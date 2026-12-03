package co.com.crediya.autenticacion.infrastructure;

import co.com.crediya.autenticacion.TestData;
import co.com.crediya.autenticacion.domain.model.Rol;
import co.com.crediya.autenticacion.infrastructure.adapter.out.persistence.UsuarioEntity;
import co.com.crediya.autenticacion.infrastructure.adapter.out.persistence.UsuarioPersistenceAdapter;
import co.com.crediya.autenticacion.infrastructure.adapter.out.persistence.UsuarioR2dbcRepository;
import co.com.crediya.autenticacion.infrastructure.adapter.out.security.BCryptCifradoClaveAdapter;
import co.com.crediya.autenticacion.infrastructure.adapter.out.security.JwtGeneradorTokenAdapter;
import co.com.crediya.autenticacion.infrastructure.security.JwtProveedor;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AdaptadoresTest {

    private final UsuarioR2dbcRepository repository = mock(UsuarioR2dbcRepository.class);
    private final UsuarioPersistenceAdapter adapter = new UsuarioPersistenceAdapter(repository);

    private UsuarioEntity entidad() {
        return new UsuarioEntity(1L, "Juan", "Perez", null, null, null, "juan.perez@correo.com",
                "1037654321", new BigDecimal("3500000"), "hash", 3);
    }

    @Test
    void guardaYMapeaElUsuario() {
        when(repository.save(any())).thenReturn(Mono.just(entidad()));

        StepVerifier.create(adapter.guardar(TestData.usuarioValido()))
                .expectNextMatches(u -> u.id() == 1L && u.rol() == Rol.CLIENTE)
                .verifyComplete();
    }

    @Test
    void consultasDelRepositorio() {
        when(repository.existsByCorreoElectronico("a@b.co")).thenReturn(Mono.just(true));
        when(repository.existsByDocumentoIdentidad("123")).thenReturn(Mono.just(false));
        when(repository.findByCorreoElectronico("juan.perez@correo.com")).thenReturn(Mono.just(entidad()));
        when(repository.findByCorreoElectronicoIn(List.of("juan.perez@correo.com"))).thenReturn(Flux.just(entidad()));

        StepVerifier.create(adapter.existePorCorreo("a@b.co")).expectNext(true).verifyComplete();
        StepVerifier.create(adapter.existePorDocumento("123")).expectNext(false).verifyComplete();
        StepVerifier.create(adapter.buscarPorCorreo("juan.perez@correo.com")).expectNextCount(1).verifyComplete();
        StepVerifier.create(adapter.buscarPorCorreos(List.of("juan.perez@correo.com")))
                .expectNextMatches(u -> u.nombreCompleto().equals("Juan Perez"))
                .verifyComplete();
    }

    @Test
    void bcryptCifraYVerifica() {
        var bcrypt = new BCryptCifradoClaveAdapter();
        String hash = bcrypt.cifrar("ClaveSegura1*");

        assertThat(hash).isNotEqualTo("ClaveSegura1*");
        assertThat(bcrypt.coincide("ClaveSegura1*", hash)).isTrue();
        assertThat(bcrypt.coincide("otra", hash)).isFalse();
    }

    @Test
    void adaptadorDeTokenDelegaEnElProveedor() {
        var adaptador = new JwtGeneradorTokenAdapter(new JwtProveedor(JwtProveedorTest.SECRETO, 10));

        assertThat(adaptador.generar(TestData.usuarioGuardado()).expiraEnSegundos()).isEqualTo(600);
    }
}
