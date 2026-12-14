package es.um.calso.dojoreservation.domain.port;

/**
 * El proveedor de IA ha respondido con un documento que no cumple el contrato (CA-03.1):
 * JSON no analizable, campos ausentes o valores no admitidos. No se repara la respuesta.
 */
public class InvalidAiResponseException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public InvalidAiResponseException(String message) {
        super(message);
    }

    public InvalidAiResponseException(String message, Throwable cause) {
        super(message, cause);
    }
}
