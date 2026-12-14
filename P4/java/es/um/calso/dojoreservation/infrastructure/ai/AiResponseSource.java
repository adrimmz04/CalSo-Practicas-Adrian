package es.um.calso.dojoreservation.infrastructure.ai;

/**
 * Origen del texto que responde el servicio de IA para una sesión (en producción, el cuerpo de
 * la respuesta HTTP). En las pruebas se sustituye por un stub con respuestas literales.
 */
@FunctionalInterface
public interface AiResponseSource {

    String fetchProposal(String dojoId, String sessionId);
}
