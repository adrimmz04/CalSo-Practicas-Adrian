package es.um.calso.dojoreservation.domain.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

/** Pruebas de clase de TechnicalExercise, más el contrato heredado de Exercise. */
class TechnicalExerciseTest extends ExerciseContractTest {

    @Override
    protected Exercise admissibleExercise() {
        return new TechnicalExercise("Basic BO movements", 30, Set.of(BO));
    }

    @Test
    void testGivenRequiredNunchakuWhenDojoHasBoAndKatanaThenWeaponsAreNotAvailable() {
        Exercise exercise = new TechnicalExercise("Nunchaku basic forms", 30, Set.of(new Weapon("NUNCHAKU")));

        assertFalse(exercise.areRequiredWeaponsAvailableIn(Set.of(BO, KATANA)));
    }

    @Test
    void testGivenNoRequiredWeaponsWhenDojoHasNoWeaponsThenWeaponsAreAvailable() {
        Exercise exercise = new TechnicalExercise("Footwork and stances", 30, Set.of());

        assertTrue(exercise.areRequiredWeaponsAvailableIn(Set.of()));
    }

    @Test
    void testGivenTechnicalExerciseWhenBeginnerSessionThenIntensityRestrictionDoesNotApply() {
        assertTrue(admissibleExercise().isIntensityAllowedFor(TrainingLevel.BEGINNER));
    }

    @Test
    void testGivenMutableSetOfWeaponsWhenItChangesAfterCreationThenExerciseKeepsItsOwnCopy() {
        Set<Weapon> weapons = new HashSet<>(Set.of(BO));
        TechnicalExercise exercise = new TechnicalExercise("Basic BO movements", 30, weapons);

        weapons.add(new Weapon("NUNCHAKU"));

        assertTrue(exercise.areRequiredWeaponsAvailableIn(Set.of(BO)));
    }
}
