package es.um.calso.dojoreservation.application;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import es.um.calso.dojoreservation.domain.model.Exercise;
import es.um.calso.dojoreservation.domain.model.Intensity;
import es.um.calso.dojoreservation.domain.model.PhysicalExercise;
import es.um.calso.dojoreservation.domain.model.RejectionReason;
import es.um.calso.dojoreservation.domain.model.TechnicalExercise;
import es.um.calso.dojoreservation.domain.model.TrainingProposal;
import es.um.calso.dojoreservation.domain.model.Weapon;
import es.um.calso.dojoreservation.infrastructure.persistence.InMemoryDojoRepository;
import es.um.calso.dojoreservation.infrastructure.persistence.InMemoryTrainingProposalRepository;

/**
 * Pruebas del registro de propuestas detalladas, con lista de ejercicios (HU-02).
 * SES-001 (DOJO-01) es BEGINNER, admite 60 minutos y el dojo dispone de BO y KATANA.
 * El repositorio de propuestas en memoria actúa como fake con estado.
 */
class RegisterDetailedTrainingProposalTest {

    private final InMemoryTrainingProposalRepository proposals = new InMemoryTrainingProposalRepository();
    private final RegisterTrainingProposalUseCase useCase =
            new RegisterTrainingProposalUseCase(new InMemoryDojoRepository(), proposals);

    // BDD-05a
    @Test
    void testGivenBeginnerSessionOf60MinutesWhenRegisterMixedProposalOf45ThenAcceptedAndRetrievableWithBothExercises() {
        List<Exercise> exercises = List.of(
                new TechnicalExercise("Basic BO movements", 25, Set.of(new Weapon("BO"))),
                new PhysicalExercise("Low-intensity mobility", 20, Intensity.LOW));

        RegistrationResult result = useCase.registerDetailed("DOJO-01", "SES-001", "PROP-MIX-005A", 45, exercises);

        TrainingProposal stored = proposals.findById("PROP-MIX-005A").orElseThrow();
        assertAll(
                () -> assertTrue(result.isAccepted()),
                () -> assertEquals("DOJO-01", stored.dojoId()),
                () -> assertEquals("SES-001", stored.sessionId()),
                () -> assertEquals(45, stored.durationMinutes()),
                () -> assertEquals(exercises, stored.exercises()));
    }

    // BDD-05c
    @Test
    void testGivenBeginnerSessionOf60MinutesWhenRegisterDetailedProposalWithEmptyListThenRejectedWithExercisesRequired() {
        RegistrationResult result = useCase.registerDetailed("DOJO-01", "SES-001", "PROP-MIX-005C", 45, List.of());

        assertRejectedAndNotStored(result, RejectionReason.EXERCISES_REQUIRED, "PROP-MIX-005C");
    }

    // BDD-05d (0 minutos, suma 0 + 45 = 45) y su equivalente negativo (-5 + 50 = 45), exigido solo en JUnit
    @ParameterizedTest(name = "técnico de {0} min + físico de {1} min")
    @CsvSource({"0, 45", "-5, 50"})
    void testGivenBeginnerSessionOf60MinutesWhenAnExerciseHasNonPositiveDurationThenRejectedWithInvalidExerciseDuration(
            int technicalMinutes, int physicalMinutes) {
        List<Exercise> exercises = List.of(
                new TechnicalExercise("Basic BO movements", technicalMinutes, Set.of(new Weapon("BO"))),
                new PhysicalExercise("Low-intensity mobility", physicalMinutes, Intensity.LOW));

        RegistrationResult result = useCase.registerDetailed("DOJO-01", "SES-001", "PROP-MIX-005D", 45, exercises);

        assertRejectedAndNotStored(result, RejectionReason.INVALID_EXERCISE_DURATION, "PROP-MIX-005D");
    }

    // BDD-05b
    @Test
    void testGivenBeginnerSessionOf60MinutesWhenExercisesAddUpTo45ButProposalDeclares50ThenRejectedWithMismatch() {
        List<Exercise> exercises = List.of(
                new TechnicalExercise("Basic BO movements", 25, Set.of(new Weapon("BO"))),
                new PhysicalExercise("Low-intensity mobility", 20, Intensity.LOW));

        RegistrationResult result = useCase.registerDetailed("DOJO-01", "SES-001", "PROP-MIX-005B", 50, exercises);

        assertRejectedAndNotStored(result, RejectionReason.EXERCISE_DURATION_MISMATCH, "PROP-MIX-005B");
    }

    // BDD-05
    @Test
    void testGivenBeginnerSessionWhenPhysicalExerciseIsHighIntensityThenRejectedWithIntensityNotAllowed() {
        List<Exercise> exercises = List.of(new PhysicalExercise("High-intensity interval", 45, Intensity.HIGH));

        RegistrationResult result = useCase.registerDetailed("DOJO-01", "SES-001", "PROP-FIS-005", 45, exercises);

        assertRejectedAndNotStored(result, RejectionReason.INTENSITY_NOT_ALLOWED, "PROP-FIS-005");
    }

    // BDD-04
    @Test
    void testGivenDojoWithBoAndKatanaWhenTechnicalExerciseRequiresNunchakuThenRejectedWithRequiredWeaponUnavailable() {
        List<Exercise> exercises = List.of(
                new TechnicalExercise("Nunchaku basic forms", 45, Set.of(new Weapon("NUNCHAKU"))));

        RegistrationResult result = useCase.registerDetailed("DOJO-01", "SES-001", "PROP-TEC-004", 45, exercises);

        assertRejectedAndNotStored(result, RejectionReason.REQUIRED_WEAPON_UNAVAILABLE, "PROP-TEC-004");
    }

    // CA-02.1c: ante varias infracciones de los puntos 1-4 se comunica la primera de la secuencia
    @ParameterizedTest(name = "lista vacía con duración declarada {0} -> {1}")
    @CsvSource({"75, PROPOSAL_EXCEEDS_AVAILABLE_DURATION", "0, INVALID_PROPOSAL_DURATION"})
    void testGivenEmptyListAndInvalidGlobalDurationWhenRegisterThenGlobalDurationReasonComesFirst(
            int declaredMinutes, RejectionReason expected) {
        RegistrationResult result = useCase.registerDetailed("DOJO-01", "SES-001", "PROP-ORD-1", declaredMinutes,
                List.of());

        assertRejectedAndNotStored(result, expected, "PROP-ORD-1");
    }

    // CA-02.1c: duración individual nula y suma incoherente a la vez -> manda la duración individual
    @Test
    void testGivenZeroMinuteExerciseAndWrongSumWhenRegisterThenInvalidExerciseDurationComesFirst() {
        List<Exercise> exercises = List.of(
                new TechnicalExercise("Basic BO movements", 0, Set.of(new Weapon("BO"))),
                new PhysicalExercise("Low-intensity mobility", 40, Intensity.LOW));

        RegistrationResult result = useCase.registerDetailed("DOJO-01", "SES-001", "PROP-ORD-2", 45, exercises);

        assertRejectedAndNotStored(result, RejectionReason.INVALID_EXERCISE_DURATION, "PROP-ORD-2");
    }

    // CA-02.1c punto 5: la intensidad se comprueba antes que las armas
    @Test
    void testGivenHighIntensityAndUnavailableWeaponWhenRegisterThenIntensityNotAllowedComesFirst() {
        List<Exercise> exercises = List.of(
                new TechnicalExercise("Nunchaku basic forms", 25, Set.of(new Weapon("NUNCHAKU"))),
                new PhysicalExercise("High-intensity interval", 20, Intensity.HIGH));

        RegistrationResult result = useCase.registerDetailed("DOJO-01", "SES-001", "PROP-ORD-3", 45, exercises);

        assertRejectedAndNotStored(result, RejectionReason.INTENSITY_NOT_ALLOWED, "PROP-ORD-3");
    }

    // CA-02.1c: las reglas de estructura (1-4) van antes que las restricciones (5)
    @Test
    void testGivenWrongSumAndHighIntensityWhenRegisterThenMismatchComesFirst() {
        List<Exercise> exercises = List.of(
                new TechnicalExercise("Basic BO movements", 25, Set.of(new Weapon("BO"))),
                new PhysicalExercise("High-intensity interval", 20, Intensity.HIGH));

        RegistrationResult result = useCase.registerDetailed("DOJO-01", "SES-001", "PROP-ORD-4", 50, exercises);

        assertRejectedAndNotStored(result, RejectionReason.EXERCISE_DURATION_MISMATCH, "PROP-ORD-4");
    }

    // CA-02.2: un ejercicio técnico sin armas requeridas se admite
    @Test
    void testGivenTechnicalExerciseWithoutRequiredWeaponsWhenRegisterThenAccepted() {
        List<Exercise> exercises = List.of(new TechnicalExercise("Footwork and stances", 45, Set.of()));

        RegistrationResult result = useCase.registerDetailed("DOJO-01", "SES-001", "PROP-TEC-NONE", 45, exercises);

        assertAll(
                () -> assertTrue(result.isAccepted()),
                () -> assertEquals(exercises, proposals.findById("PROP-TEC-NONE").orElseThrow().exercises()));
    }

    private void assertRejectedAndNotStored(RegistrationResult result, RejectionReason reason, String proposalId) {
        assertAll(
                () -> assertFalse(result.isAccepted()),
                () -> assertEquals(Optional.of(reason), result.rejectionReason()),
                () -> assertTrue(proposals.findById(proposalId).isEmpty()));
    }
}
