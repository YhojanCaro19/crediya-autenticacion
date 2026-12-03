package co.com.crediya.autenticacion.infrastructure.adapter.in.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record LoginRequest(
        @Schema(example = "admin@crediya.com") String correoElectronico,
        @Schema(example = "Admin123*") String clave) {
}
