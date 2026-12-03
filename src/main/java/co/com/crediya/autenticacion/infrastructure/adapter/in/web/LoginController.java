package co.com.crediya.autenticacion.infrastructure.adapter.in.web;

import co.com.crediya.autenticacion.domain.port.in.IniciarSesionUseCase;
import co.com.crediya.autenticacion.infrastructure.adapter.in.web.dto.LoginRequest;
import co.com.crediya.autenticacion.infrastructure.adapter.in.web.dto.LoginResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/login")
@Tag(name = "Login", description = "HU-3 Autenticacion con JWT")
public class LoginController {

    private static final Logger log = LoggerFactory.getLogger(LoginController.class);
    private static final String TIPO_TOKEN = "Bearer";

    private final IniciarSesionUseCase iniciarSesionUseCase;

    public LoginController(IniciarSesionUseCase iniciarSesionUseCase) {
        this.iniciarSesionUseCase = iniciarSesionUseCase;
    }

    @PostMapping
    @SecurityRequirements
    @Operation(summary = "Iniciar sesion", description = "Con correo y clave. Devuelve un token JWT.")
    @ApiResponse(responseCode = "200", description = "Token generado")
    @ApiResponse(responseCode = "400", description = "Faltan datos")
    @ApiResponse(responseCode = "401", description = "Correo o clave incorrectos")
    public Mono<LoginResponse> iniciarSesion(@RequestBody LoginRequest request) {
        log.info("Intento de inicio de sesion para {}", request.correoElectronico());
        return iniciarSesionUseCase.iniciarSesion(request.correoElectronico(), request.clave())
                .map(token -> new LoginResponse(token.valor(), TIPO_TOKEN, token.expiraEnSegundos()))
                .doOnSuccess(token -> log.info("Inicio de sesion exitoso para {}", request.correoElectronico()))
                .doOnError(error -> log.warn("Inicio de sesion fallido para {}: {}",
                        request.correoElectronico(), error.getMessage()));
    }
}
