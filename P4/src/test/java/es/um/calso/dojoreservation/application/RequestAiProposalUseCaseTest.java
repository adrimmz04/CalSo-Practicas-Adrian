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

import es.um.calso.dojoreservation.domain.model.CombinedExercise;
import es.um.calso.dojoreservation.domain.model.Exercise;
import es.um.calso.dojoreservation.domain.model.Intensity;
import es.um.calso.dojoreservation.domain.model.PhysicalExercise;
import es.um.calso.dojoreservation.domain.model.ProposalDraft;
import es.um.calso.dojoreservation.domain.model.RejectionReason;
import es.um.calso.dojoreservation.domain.model.TechnicalExercise;
import es.um.calso.dojoreservation.domain.model.TrainingProposal;
import es.um.calso.dojoreservation.domain.model.Weapon;
import es.um.calso.dojoreservation.domain.port.AiProposalProvider;
import es.um.calso.dojoreservation.domain.port.AiServiceUnavailableException;
import es.um.calso.dojoreservation.domain.port.InvalidAiResponseException;
import es.um.calso.dojoreservation.infrastructure.persistence.InMemoryDojoRepository;
import es.um.calso.dojoreservation.infrastructure.persistence.InMemoryTrainingProposalRepository;

/**
 * Pruebas del caso de uso de HU-03. El proveedor de IA es un stub: una lambda que devuelve
 * una respuesta predefinida, sin JSON ni red. El repositorio de propuestas es el fake en memoria.
 */
class RequestAiProposalUseCaseTest {

    private final InMemoryTrainingProposalRepository proposals = new InMemoryTrainingProposalRepository();

    private RequestAiProposalUseCase useCaseWith(AiProposalProvider provider) {
        return new RequestAiProposalUseCase(provider,
                new RegisterTrainingProposalUseCase(new InMemoryDojoRepository(), proposals));
    }

    // BDD-06
    @Test
    void testGivenAiSuggestsMixedProposalOf45WhenRequestedForSes001ThenAcceptedAndLinkedToTheSelectedSession() {
        List<Exercise> exercises = List.of(
                new TechnicalExercise("Basic BO movements", 25, Set.of(new Weapon("BO"))),
                new PhysicalExercise("Low-intensity mobility", 20, Intensity.LOW));
        AiProposalProvider stub = (dojoId, sessionId) -> new ProposalDraft("PROP-IA-001", 45, exercises);

        RegistrationResult result = useCaseWith(stub).requestFor("DOJO-01", "SES-001");

        TrainingProposal stored = proposals.findById("PROP-IA-001").orElseThrow();
        assertAll(
                () -> assertTrue(result.isAccepted()),
                () -> assertEquals("DOJO-01", stored.dojoId()),
                () -> assertEquals("SES-001", stored.sessionId()),
                () -> assertEquals(45, stored.durationMinutes()),
                () -> assertEquals(exercises, stored.exercises()));
    }

    // BDD-08
    @Test
    void testGivenProviderWithInvalidResponseWhenRequestedThenRejectedWithExternalResponseInvalidAndNothingStored() {
        AiProposalProvider stub = (dojoId, sessionId) -> {
            throw new InvalidAiResponseException("AI response is not valid JSON");
        };

        RegistrationResult result = useCaseWith(stub).requestFor("DOJO-01", "SES-001");

        assertRejectedWithNothingStored(result, RejectionReason.EXTERNAL_RESPONSE_INVALID);
    }

    // BDD-09
    @Test
    void testGivenUnavailableProviderWhenRequestedThenRejectedWithAiServiceUnavailableAndNothingStored() {
        AiProposalProvider stub = (dojoId, sessionId) -> {
            throw new AiServiceUnavailableException("AI service error: Invalid access");
        };

        RegistrationResult result = useCaseWith(stub).requestFor("DOJO-01", "SES-001");

        assertRejectedWithNothingStored(result, RejectionReason.AI_SERVICE_UNAVAILABLE);
    }

    // BDD-13d y BDD-13e: un combinado desequilibrado se rechaza y no se registra
    @ParameterizedTest(name = "{0}: técnico {1} / físico {2}")
    @CsvSource({"BDD-13d, 11, 19", "BDD-13e, 19, 11"})
    void testGivenUnbalancedCombinedWhenRequestedThenRejectedWithCombinedExerciseUnbalanced(
            String example, int technicalMinutes, int physicalMinutes) {
        RegistrationResult result = useCaseWith(combinedOf(technicalMinutes, physicalMinutes))
                .requestFor("DOJO-01", "SES-001");

        assertRejectedWithNothingStored(result, RejectionReason.COMBINED_EXERCISE_UNBALANCED);
    }

    // BDD-13a, 13b y 13c: los límites incluidos se aceptan y quedan vinculados a SES-001
    @ParameterizedTest(name = "{0}: técnico {1} / físico {2}")
    @CsvSource({"BDD-13a, 15, 15", "BDD-13b, 12, 18", "BDD-13c, 18, 12"})
    void testGivenBalancedCombinedAtTheLimitsWhenRequestedThenAcceptedAndLinkedToSes001(
            String example, int technicalMinutes, int physicalMinutes) {
        RegistrationResult result = useCaseWith(combinedOf(technicalMinutes, physicalMinutes))
                .requestFor("DOJO-01", "SES-001");

        TrainingProposal stored = proposals.findById("PROP-IA-010").orElseThrow();
        assertAll(
                () -> assertTrue(result.isAccepted()),
                () -> assertEquals("SES-001", stored.sessionId()),
                () -> assertEquals(30, stored.durationMinutes()));
    }

    /** Stub del proveedor con el JSON de referencia de BDD-13 ya traducido: un combinado de 30 minutos. */
    private static AiProposalProvider combinedOf(int technicalMinutes, int physicalMinutes) {
        CombinedExercise combined = new CombinedExercise("Basic mixed training",
                new TechnicalExercise("BO basics", technicalMinutes, Set.of(new Weapon("BO"))),
                new PhysicalExercise("Mobility", physicalMinutes, Intensity.LOW));
        return (dojoId, sessionId) -> new ProposalDraft("PROP-IA-010", 30, List.of(combined));
    }

    private void assertRejectedWithNothingStored(RegistrationResult result, RejectionReason reason) {
        assertAll(
                () -> assertFalse(result.isAccepted()),
                () -> assertEquals(Optional.of(reason), result.rejectionReason()),
                () -> assertTrue(proposals.findById("PROP-IA-010").isEmpty()));
    }
}
