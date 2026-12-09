package es.um.calso.dojoreservation.domain.model;

/**
 * Motivos de rechazo de una propuesta de entrenamiento acordados en el contrato de aceptación.
 * Solo se incorporan los que exigen los escenarios ya trabajados.
 */
public enum RejectionReason {
    INVALID_PROPOSAL_DURATION,
    PROPOSAL_EXCEEDS_AVAILABLE_DURATION,
    EXERCISES_REQUIRED,
    INVALID_EXERCISE_DURATION,
    EXERCISE_DURATION_MISMATCH,
    INTENSITY_NOT_ALLOWED,
    REQUIRED_WEAPON_UNAVAILABLE,
    EXTERNAL_RESPONSE_INVALID,
    AI_SERVICE_UNAVAILABLE,
    COMBINED_EXERCISE_UNBALANCED
}
