package es.um.calso.dojoreservation.application;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import es.um.calso.dojoreservation.domain.model.Exercise;
import es.um.calso.dojoreservation.domain.model.Intensity;
import es.um.calso.dojoreservation.domain.model.PhysicalExercise;
import es.um.calso.dojoreservation.domain.model.ProposalDraft;
import es.um.calso.dojoreservation.domain.model.TechnicalExercise;
import es.um.calso.dojoreservation.domain.model.TrainingProposal;
import es.um.calso.dojoreservation.domain.model.Weapon;
import es.um.calso.dojoreservation.domain.port.AiProposalProvider;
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
}
