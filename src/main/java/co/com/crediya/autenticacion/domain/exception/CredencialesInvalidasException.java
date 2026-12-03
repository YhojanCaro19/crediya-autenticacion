package co.com.crediya.autenticacion.domain.exception;

public class CredencialesInvalidasException extends NegocioException {

    public CredencialesInvalidasException() {
        super("Correo o clave incorrectos");
    }
}
