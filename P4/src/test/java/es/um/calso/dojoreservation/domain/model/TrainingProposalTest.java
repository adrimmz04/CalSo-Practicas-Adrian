package es.um.calso.dojoreservation.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Pruebas de clase de TrainingProposal con ejercicios combinados: orden de validación
 * (CA-03.3 y acuerdo 4) y duración positiva de cada parte (CA-03.4).
 * SES-001: BEGINNER, 60 minutos; el dojo solo dispone de BO.
 */
class TrainingProposalTest {

    private static final TrainingSession SES_001 = new TrainingSession("SES-001", 60, TrainingLevel.BEGINNER);
    private static final Set<Weapon> DOJO_WEAPONS = Set.of(new Weapon("BO"));

    private static CombinedExercise combined(int technicalMinutes, String weapon, int physicalMinutes,
                                             Intensity intensity) {
        return new CombinedExercise("Basic mixed training",
                new TechnicalExercise("BO basics", technicalMinutes, Set.of(new Weapon(weapon))),
                new PhysicalExercise("Mobility", physicalMinutes, intensity));
    }

    private static Optional<RejectionReason> evaluate(int declaredMinutes, Exercise exercise) {
        return new TrainingProposal("PROP-IA-010", "DOJO-01", "SES-001", declaredMinutes, List.of(exercise))
                .detailedRejectionReasonFor(SES_001, DOJO_WEAPONS);
    }

    // BDD-13d: el equilibrio se comunica antes que la intensidad y las armas
    @Test
    void testGivenUnbalancedCombinedWithHighIntensityAndNunchakuWhenEvaluatedThenUnbalancedComesFirst() {
        assertEquals(Optional.of(RejectionReason.COMBINED_EXERCISE_UNBALANCED),
                evaluate(30, combined(11, "NUNCHAKU", 19, Intensity.HIGH)));
    }

    // CA-03.3: la duración global va antes que cualquier regla del combinado
    @Test
    void testGivenProposalOver60MinutesWithUnbalancedCombinedWhenEvaluatedThenExceedsComesFirst() {
        assertEquals(Optional.of(RejectionReason.PROPOSAL_EXCEEDS_AVAILABLE_DURATION),
                evaluate(75, combined(15, "BO", 60, Intensity.HIGH)));
    }

    // CA-03.4: ambas partes deben durar más de 0 minutos; es un error de estructura, anterior al equilibrio
    @ParameterizedTest(name = "técnico {0} / físico {1}")
    @CsvSource({"0, 30", "-5, 35", "30, 0"})
    void testGivenCombinedWithNonPositivePartWhenEvaluatedThenInvalidExerciseDuration(int technicalMinutes,
                                                                                        int physicalMinutes) {
        assertEquals(Optional.of(RejectionReason.INVALID_EXERCISE_DURATION),
                evaluate(30, combined(technicalMinutes, "BO", physicalMinutes, Intensity.LOW)));
    }
}
