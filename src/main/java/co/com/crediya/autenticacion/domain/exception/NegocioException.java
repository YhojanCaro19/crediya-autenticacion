package co.com.crediya.autenticacion.domain.exception;

/**
 * Excepcion base de negocio. Cada subclase se traduce a un codigo HTTP en la capa web.
 */
public abstract class NegocioException extends RuntimeException {

    protected NegocioException(String mensaje) {
        super(mensaje);
    }
}
