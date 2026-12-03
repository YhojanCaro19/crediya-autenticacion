package co.com.crediya.autenticacion.application;

import co.com.crediya.autenticacion.TestData;
import co.com.crediya.autenticacion.application.usecase.RegistrarUsuarioService;
import co.com.crediya.autenticacion.domain.exception.AccesoDenegadoException;
import co.com.crediya.autenticacion.domain.exception.RecursoDuplicadoException;
import co.com.crediya.autenticacion.domain.exception.ValidacionException;
import co.com.crediya.autenticacion.domain.model.Rol;
import co.com.crediya.autenticacion.domain.model.Usuario;
import co.com.crediya.autenticacion.domain.port.out.CifradoClavePort;
import co.com.crediya.autenticacion.domain.port.out.UsuarioRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegistrarUsuarioServiceTest {

    @Mock
    private UsuarioRepositoryPort repository;
    @Mock
    private CifradoClavePort cifrado;

    private RegistrarUsuarioService service;

    @BeforeEach
    void setUp() {
        service = new RegistrarUsuarioService(repository, cifrado);
    }

    @Test
    void registraUsuarioConClaveCifradaYCorreoNormalizado() {
        when(repository.existePorCorreo("juan.perez@correo.com")).thenReturn(Mono.just(false));
        when(repository.existePorDocumento("1037654321")).thenReturn(Mono.just(false));
        when(cifrado.cifrar("ClaveSegura1*")).thenReturn("$2a$hash");
        when(repository.guardar(any())).thenReturn(Mono.just(TestData.usuarioGuardado()));

        StepVerifier.create(service.registrar(TestData.usuarioValido(), Rol.ASESOR))
                .expectNextMatches(u -> u.id() == 1L)
                .verifyComplete();

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(repository).guardar(captor.capture());
        assertThat(captor.getValue().clave()).isEqualTo("$2a$hash");
        assertThat(captor.getValue().correoElectronico()).isEqualTo("juan.perez@correo.com");
    }

    @Test
    void asignaRolClientePorDefecto() {
        Usuario sinRol = TestData.usuarioValido().conRol(null);
        when(repository.existePorCorreo(anyString())).thenReturn(Mono.just(false));
        when(repository.existePorDocumento(anyString())).thenReturn(Mono.just(false));
        when(cifrado.cifrar(anyString())).thenReturn("hash");
        when(repository.guardar(any())).thenAnswer(inv -> Mono.just(inv.getArgument(0)));

        StepVerifier.create(service.registrar(sinRol, Rol.ADMIN))
                .expectNextMatches(u -> u.rol() == Rol.CLIENTE)
                .verifyComplete();
    }

    @Test
    void fallaSiElCorreoYaExiste() {
        when(repository.existePorCorreo(anyString())).thenReturn(Mono.just(true));

        StepVerifier.create(service.registrar(TestData.usuarioValido(), Rol.ADMIN))
                .expectError(RecursoDuplicadoException.class)
                .verify();
        verify(repository, never()).guardar(any());
    }

    @Test
    void fallaSiElDocumentoYaExiste() {
        when(repository.existePorCorreo(anyString())).thenReturn(Mono.just(false));
        when(repository.existePorDocumento(anyString())).thenReturn(Mono.just(true));

        StepVerifier.create(service.registrar(TestData.usuarioValido(), Rol.ADMIN))
                .expectError(RecursoDuplicadoException.class)
                .verify();
    }

    @Test
    void fallaSiLosDatosSonInvalidos() {
        Usuario invalido = new Usuario(null, "", "", null, null, null, "x", "1", null, null, null);

        StepVerifier.create(service.registrar(invalido, Rol.ADMIN))
                .expectError(ValidacionException.class)
                .verify();
        verify(repository, never()).existePorCorreo(anyString());
    }

    @Test
    void asesorNoPuedeCrearAdministradores() {
        Usuario admin = TestData.usuarioValido().conRol(Rol.ADMIN);

        StepVerifier.create(service.registrar(admin, Rol.ASESOR))
                .expectError(AccesoDenegadoException.class)
                .verify();
    }
}
