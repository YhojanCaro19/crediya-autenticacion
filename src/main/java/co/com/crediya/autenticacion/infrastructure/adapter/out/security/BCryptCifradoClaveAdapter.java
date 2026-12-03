package co.com.crediya.autenticacion.infrastructure.adapter.out.security;

import co.com.crediya.autenticacion.domain.port.out.CifradoClavePort;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class BCryptCifradoClaveAdapter implements CifradoClavePort {

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Override
    public String cifrar(String clavePlana) {
        return encoder.encode(clavePlana);
    }

    @Override
    public boolean coincide(String clavePlana, String claveCifrada) {
        return encoder.matches(clavePlana, claveCifrada);
    }
}
