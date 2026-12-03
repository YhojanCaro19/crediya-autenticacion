package co.com.crediya.autenticacion.domain.port.out;

import co.com.crediya.autenticacion.domain.model.Token;
import co.com.crediya.autenticacion.domain.model.Usuario;

public interface GeneradorTokenPort {

    Token generar(Usuario usuario);
}
