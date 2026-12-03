package co.com.crediya.autenticacion.infrastructure.config;

import co.com.crediya.autenticacion.application.usecase.ConsultarUsuariosService;
import co.com.crediya.autenticacion.application.usecase.IniciarSesionService;
import co.com.crediya.autenticacion.application.usecase.RegistrarUsuarioService;
import co.com.crediya.autenticacion.domain.port.in.ConsultarUsuariosUseCase;
import co.com.crediya.autenticacion.domain.port.in.IniciarSesionUseCase;
import co.com.crediya.autenticacion.domain.port.in.RegistrarUsuarioUseCase;
import co.com.crediya.autenticacion.domain.port.out.CifradoClavePort;
import co.com.crediya.autenticacion.domain.port.out.GeneradorTokenPort;
import co.com.crediya.autenticacion.domain.port.out.UsuarioRepositoryPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Conecta los casos de uso (dominio puro) con sus adaptadores. El dominio no conoce Spring.
 */
@Configuration
public class UseCaseConfig {

    @Bean
    public RegistrarUsuarioUseCase registrarUsuarioUseCase(UsuarioRepositoryPort repository,
                                                           CifradoClavePort cifrado) {
        return new RegistrarUsuarioService(repository, cifrado);
    }

    @Bean
    public IniciarSesionUseCase iniciarSesionUseCase(UsuarioRepositoryPort repository, CifradoClavePort cifrado,
                                                     GeneradorTokenPort generadorToken) {
        return new IniciarSesionService(repository, cifrado, generadorToken);
    }

    @Bean
    public ConsultarUsuariosUseCase consultarUsuariosUseCase(UsuarioRepositoryPort repository) {
        return new ConsultarUsuariosService(repository);
    }
}
