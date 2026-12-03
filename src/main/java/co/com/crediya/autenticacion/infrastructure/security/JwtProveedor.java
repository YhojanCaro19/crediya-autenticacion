package co.com.crediya.autenticacion.infrastructure.security;

import co.com.crediya.autenticacion.domain.model.Rol;
import co.com.crediya.autenticacion.domain.model.Token;
import co.com.crediya.autenticacion.domain.model.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Optional;

/**
 * Genera y valida tokens JWT firmados con HMAC-SHA256.
 */
@Component
public class JwtProveedor {

    public static final String CLAIM_ROL = "rol";
    public static final String CLAIM_DOCUMENTO = "documento";
    public static final String CLAIM_NOMBRE = "nombre";

    private final SecretKey llave;
    private final long expiracionMinutos;

    public JwtProveedor(@Value("${seguridad.jwt.secreto}") String secretoBase64,
                        @Value("${seguridad.jwt.expiracion-minutos}") long expiracionMinutos) {
        this.llave = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secretoBase64));
        this.expiracionMinutos = expiracionMinutos;
    }

    public Token generar(Usuario usuario) {
        Instant ahora = Instant.now();
        Instant expira = ahora.plus(expiracionMinutos, ChronoUnit.MINUTES);
        String jwt = Jwts.builder()
                .subject(usuario.correoElectronico())
                .claim(CLAIM_ROL, usuario.rol().name())
                .claim(CLAIM_DOCUMENTO, usuario.documentoIdentidad())
                .claim(CLAIM_NOMBRE, usuario.nombreCompleto())
                .issuedAt(Date.from(ahora))
                .expiration(Date.from(expira))
                .signWith(llave)
                .compact();
        return new Token(jwt, expiracionMinutos * 60);
    }

    public Optional<UsuarioAutenticado> validar(String jwt) {
        try {
            Claims claims = Jwts.parser().verifyWith(llave).build().parseSignedClaims(jwt).getPayload();
            return Optional.of(new UsuarioAutenticado(
                    claims.getSubject(),
                    claims.get(CLAIM_DOCUMENTO, String.class),
                    Rol.valueOf(claims.get(CLAIM_ROL, String.class))));
        } catch (JwtException | IllegalArgumentException | NullPointerException e) {
            return Optional.empty();
        }
    }
}
