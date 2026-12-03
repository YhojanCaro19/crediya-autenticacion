package co.com.crediya.autenticacion.infrastructure.adapter.out.security;

import co.com.crediya.autenticacion.domain.model.Token;
import co.com.crediya.autenticacion.domain.model.Usuario;
import co.com.crediya.autenticacion.domain.port.out.GeneradorTokenPort;
import co.com.crediya.autenticacion.infrastructure.security.JwtProveedor;
import org.springframework.stereotype.Component;

@Component
public class JwtGeneradorTokenAdapter implements GeneradorTokenPort {

    private final JwtProveedor jwtProveedor;

    public JwtGeneradorTokenAdapter(JwtProveedor jwtProveedor) {
        this.jwtProveedor = jwtProveedor;
    }

    @Override
    public Token generar(Usuario usuario) {
        return jwtProveedor.generar(usuario);
    }
}
