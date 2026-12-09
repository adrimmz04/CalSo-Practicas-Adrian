package es.um.calso.dojoreservation.domain.model;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Propuesta de entrenamiento para una sesión ya programada.
 * Guarda las referencias al dojo y a la sesión, no la sesión misma: la propuesta
 * no forma parte del agregado Dojo y se almacena en su propio repositorio.
 * Una propuesta básica (HU-01) no especifica ejercicios; una detallada (HU-02) lleva su lista.
 */
public record TrainingProposal(String id, String dojoId, String sessionId, int durationMinutes,
                               List<Exercise> exercises) {

    public TrainingProposal {
        exercises = List.copyOf(exercises);
    }

    /** Propuesta básica, sin ejercicios especificados. */
    public TrainingProposal(String id, String dojoId, String sessionId, int durationMinutes) {
        this(id, dojoId, sessionId, durationMinutes, List.of());
    }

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

    /**
     * Comprueba una propuesta detallada contra su sesión de destino y las armas de su dojo:
     * primero las reglas de duración global y después las de su lista de ejercicios.
     *
     * @return el primer motivo de rechazo, o vacío si la propuesta es admisible
     */
    public Optional<RejectionReason> detailedRejectionReasonFor(TrainingSession session, Set<Weapon> availableWeapons) {
        Optional<RejectionReason> durationReason = rejectionReasonFor(session);
        if (durationReason.isPresent()) {
            return durationReason;
        }
        if (exercises.isEmpty()) {
            return Optional.of(RejectionReason.EXERCISES_REQUIRED);
        }
        if (exercises.stream().anyMatch(exercise -> exercise.durationMinutes() <= 0)) {
            return Optional.of(RejectionReason.INVALID_EXERCISE_DURATION);
        }
        if (exercises.stream().mapToInt(Exercise::durationMinutes).sum() != durationMinutes) {
            return Optional.of(RejectionReason.EXERCISE_DURATION_MISMATCH);
        }
        if (exercises.stream().anyMatch(exercise -> !exercise.isBalanced())) {
            return Optional.of(RejectionReason.COMBINED_EXERCISE_UNBALANCED);
        }
        if (exercises.stream().anyMatch(exercise -> !exercise.isIntensityAllowedFor(session.level()))) {
            return Optional.of(RejectionReason.INTENSITY_NOT_ALLOWED);
        }
        if (exercises.stream().anyMatch(exercise -> !exercise.areRequiredWeaponsAvailableIn(availableWeapons))) {
            return Optional.of(RejectionReason.REQUIRED_WEAPON_UNAVAILABLE);
        }
        return Optional.empty();
    }
}
