package co.com.crediya.autenticacion.domain.exception;

import java.util.List;

public class ValidacionException extends NegocioException {

    private final List<String> errores;

    public ValidacionException(List<String> errores) {
        super("Los datos enviados no son validos");
        this.errores = List.copyOf(errores);
    }

    public List<String> getErrores() {
        return errores;
    }
}
