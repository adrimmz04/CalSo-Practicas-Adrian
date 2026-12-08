package es.um.calso.dojoreservation.domain.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;

import org.junit.jupiter.api.Test;

/** Pruebas de clase de PhysicalExercise, más el contrato heredado de Exercise. */
class PhysicalExerciseTest extends ExerciseContractTest {

    @Override
    protected Exercise admissibleExercise() {
        return new PhysicalExercise("High-intensity interval", 30, Intensity.HIGH);
    }

    @Test
    void testGivenHighIntensityWhenBeginnerSessionThenIntensityIsNotAllowed() {
        assertFalse(admissibleExercise().isIntensityAllowedFor(TrainingLevel.BEGINNER));
    }

    @Test
    void testGivenPhysicalExerciseWhenDojoHasNoWeaponsThenWeaponRestrictionDoesNotApply() {
        assertTrue(admissibleExercise().areRequiredWeaponsAvailableIn(Set.of()));
    }
}
