package co.com.crediya.autenticacion.infrastructure.adapter.in.web.dto;

public record LoginResponse(String token, String tipo, long expiraEnSegundos) {
}
