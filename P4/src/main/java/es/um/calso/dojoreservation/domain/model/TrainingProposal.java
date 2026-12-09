package es.um.calso.dojoreservation.domain.model;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;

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
     * Comprueba una propuesta detallada contra su sesión de destino y las armas de su dojo.
     * La cadena sigue literalmente el orden acordado (CA-02.1c, CA-03.3): duración global,
     * lista no vacía, duración de cada ejercicio, suma, equilibrio, intensidad y armas.
     * Solo se comunica el primer incumplimiento.
     *
     * @return el primer motivo de rechazo, o vacío si la propuesta es admisible
     */
    public Optional<RejectionReason> detailedRejectionReasonFor(TrainingSession session, Set<Weapon> availableWeapons) {
        return rejectionReasonFor(session)
                .or(() -> exercises.isEmpty() ? Optional.of(RejectionReason.EXERCISES_REQUIRED) : Optional.empty())
                .or(() -> firstViolation(Exercise::hasPositiveDuration, RejectionReason.INVALID_EXERCISE_DURATION))
                .or(() -> totalExerciseMinutes() == durationMinutes
                        ? Optional.empty()
                        : Optional.of(RejectionReason.EXERCISE_DURATION_MISMATCH))
                .or(() -> firstViolation(Exercise::isBalanced, RejectionReason.COMBINED_EXERCISE_UNBALANCED))
                .or(() -> firstViolation(exercise -> exercise.isIntensityAllowedFor(session.level()),
                        RejectionReason.INTENSITY_NOT_ALLOWED))
                .or(() -> firstViolation(exercise -> exercise.areRequiredWeaponsAvailableIn(availableWeapons),
                        RejectionReason.REQUIRED_WEAPON_UNAVAILABLE));
    }

    /** Devuelve el motivo si algún ejercicio incumple la regla; cada tipo de ejercicio decide cómo cumplirla. */
    private Optional<RejectionReason> firstViolation(Predicate<Exercise> rule, RejectionReason reason) {
        return exercises.stream().allMatch(rule) ? Optional.empty() : Optional.of(reason);
    }

    private int totalExerciseMinutes() {
        return exercises.stream().mapToInt(Exercise::durationMinutes).sum();
    }
}
