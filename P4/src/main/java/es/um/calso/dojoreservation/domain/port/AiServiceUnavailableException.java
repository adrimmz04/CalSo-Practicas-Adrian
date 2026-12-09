package es.um.calso.dojoreservation.domain.port;

/**
 * El proveedor de IA no puede atender la petición: no responde o comunica un error de servicio
 * (por ejemplo {"error": "Invalid access"}) en lugar de una propuesta.
 */
public class AiServiceUnavailableException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public AiServiceUnavailableException(String message) {
        super(message);
    }

    public AiServiceUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
