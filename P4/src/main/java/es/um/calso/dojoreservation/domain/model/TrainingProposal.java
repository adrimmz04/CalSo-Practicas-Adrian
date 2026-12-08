package es.um.calso.dojoreservation.domain.model;

/**
 * Propuesta de entrenamiento registrada para una sesión concreta.
 * Conserva la referencia completa a la sesión de destino: dojo y sesión dentro de ese dojo.
 */
public record TrainingProposal(String id, String dojoId, String sessionId, int durationMinutes) {
}
