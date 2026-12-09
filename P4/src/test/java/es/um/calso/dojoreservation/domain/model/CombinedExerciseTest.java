package es.um.calso.dojoreservation.domain.model;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Pruebas de clase de CombinedExercise (CA-03.4): un ejercicio formado por una parte técnica
 * y otra física, cuya duración es la suma de ambas y que cumple las reglas de cada parte.
 * Hereda el contrato común de Exercise: el combinado debe poder sustituir a cualquier ejercicio.
 */
class CombinedExerciseTest extends ExerciseContractTest {

    @Override
    protected Exercise admissibleExercise() {
        return combined(Set.of(BO), Intensity.HIGH);
    }

    private static CombinedExercise combined(Set<Weapon> requiredWeapons, Intensity intensity) {
        return new CombinedExercise("Basic mixed training",
                new TechnicalExercise("BO basics", 15, requiredWeapons),
                new PhysicalExercise("Mobility", 15, intensity));
    }

    // BDD-10
    @Test
    void testGivenTechnicalOf15AndPhysicalOf15WhenAskDurationThenIs30() {
        assertEquals(30, combined(Set.of(BO), Intensity.LOW).durationMinutes());
    }

    // BDD-11
    @Test
    void testGivenTechnicalPartRequiringNunchakuWhenDojoHasOnlyBoThenWeaponsAreNotAvailable() {
        Exercise exercise = combined(Set.of(new Weapon("NUNCHAKU")), Intensity.LOW);

        assertAll(
                () -> assertFalse(exercise.areRequiredWeaponsAvailableIn(Set.of(BO))),
                () -> assertTrue(combined(Set.of(BO), Intensity.LOW).areRequiredWeaponsAvailableIn(Set.of(BO))));
    }

    // BDD-12
    @Test
    void testGivenPhysicalPartHighWhenBeginnerSessionThenIntensityIsNotAllowed() {
        Exercise exercise = combined(Set.of(BO), Intensity.HIGH);

        assertAll(
                () -> assertFalse(exercise.isIntensityAllowedFor(TrainingLevel.BEGINNER)),
                () -> assertTrue(exercise.isIntensityAllowedFor(TrainingLevel.ADVANCED)));
    }

    // BDD-13a-e (CA-03.5): cada parte ocupa entre el 40 % y el 60 % del ejercicio, ambos incluidos
    @ParameterizedTest(name = "{0}: técnico {1} / físico {2} -> equilibrado: {3}")
    @CsvSource({
        "BDD-13a, 15, 15, true",
        "BDD-13b, 12, 18, true",
        "BDD-13c, 18, 12, true",
        "BDD-13d, 11, 19, false",
        "BDD-13e, 19, 11, false"
    })
    void testGivenComponentMinutesWhenCheckBalanceThenEachPartMustTakeBetween40And60Percent(
            String example, int technicalMinutes, int physicalMinutes, boolean balanced) {
        CombinedExercise exercise = new CombinedExercise("Basic mixed training",
                new TechnicalExercise("BO basics", technicalMinutes, Set.of(BO)),
                new PhysicalExercise("Mobility", physicalMinutes, Intensity.LOW));

        assertEquals(balanced, exercise.isBalanced(), example);
    }
}
