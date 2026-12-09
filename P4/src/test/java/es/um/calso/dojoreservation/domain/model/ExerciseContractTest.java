package es.um.calso.dojoreservation.domain.model;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;

/**
 * Contrato común de {@link Exercise}. Cada implementación hereda estas pruebas y aporta un
 * ejercicio admisible: si una subclase no cumple el contrato, falla aquí (sustitución de Liskov).
 */
abstract class ExerciseContractTest {

    protected static final Weapon BO = new Weapon("BO");
    protected static final Weapon KATANA = new Weapon("KATANA");

    /** Ejercicio de 30 minutos que cumple sus restricciones en una sesión ADVANCED de un dojo con BO y KATANA. */
    protected abstract Exercise admissibleExercise();

    @Test
    void testGivenAnyExerciseWhenAskItsDurationThenKeepsTheDeclaredMinutes() {
        assertEquals(30, admissibleExercise().durationMinutes());
    }

    @Test
    void testGivenAdmissibleExerciseWhenAdvancedSessionInDojoWithBoAndKatanaThenMeetsEveryRestriction() {
        Exercise exercise = admissibleExercise();

        assertAll(
                () -> assertTrue(exercise.isIntensityAllowedFor(TrainingLevel.ADVANCED)),
                () -> assertTrue(exercise.areRequiredWeaponsAvailableIn(Set.of(BO, KATANA))));
    }

    @Test
    void testGivenAdmissibleExerciseWhenCheckStructureThenHasPositiveDurationAndIsBalanced() {
        Exercise exercise = admissibleExercise();

        assertAll(
                () -> assertTrue(exercise.hasPositiveDuration()),
                () -> assertTrue(exercise.isBalanced()));
    }

    @Test
    void testGivenAnyExerciseAsOnlyContentWhenProposalIsEvaluatedThenTheProposalAcceptsIt() {
        TrainingProposal proposal = new TrainingProposal("PROP-C", "DOJO-X", "SES-X", 30,
                List.of(admissibleExercise()));

        Optional<RejectionReason> reason = proposal.detailedRejectionReasonFor(
                new TrainingSession("SES-X", 60, TrainingLevel.ADVANCED), Set.of(BO, KATANA));

        assertEquals(Optional.empty(), reason);
    }
}
