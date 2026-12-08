package es.um.calso.dojoreservation.domain.model;

import java.util.Optional;

/**
 * Propuesta de entrenamiento para una sesión ya programada.
 * Guarda las referencias al dojo y a la sesión, no la sesión misma: la propuesta
 * no forma parte del agregado Dojo y se almacena en su propio repositorio.
 */
public record TrainingProposal(String id, String dojoId, String sessionId, int durationMinutes) {

    /**
     * Comprueba la propuesta frente a las condiciones de la sesión programada.
     *
     * @return el motivo de rechazo, o vacío si la propuesta es admisible
     */
    public Optional<RejectionReason> rejectionReasonFor(TrainingSession session) {
        if (durationMinutes <= 0) {
            return Optional.of(RejectionReason.INVALID_PROPOSAL_DURATION);
        }
        if (durationMinutes > session.maximumDurationMinutes()) {
            return Optional.of(RejectionReason.PROPOSAL_EXCEEDS_AVAILABLE_DURATION);
        }
        return Optional.empty();
    }
}
