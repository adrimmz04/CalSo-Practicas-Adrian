package es.um.calso.dojoreservation.application;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;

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

    private void assertRejectedAndNotStored(RegistrationResult result, RejectionReason reason, String proposalId) {
        assertAll(
                () -> assertFalse(result.isAccepted()),
                () -> assertEquals(Optional.of(reason), result.rejectionReason()),
                () -> assertTrue(proposals.findById(proposalId).isEmpty()));
    }
}
