package es.um.calso.dojoreservation.application;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import es.um.calso.dojoreservation.domain.model.CombinedExercise;
import es.um.calso.dojoreservation.domain.model.Intensity;
import es.um.calso.dojoreservation.domain.model.PhysicalExercise;
import es.um.calso.dojoreservation.domain.model.ProposalDraft;
import es.um.calso.dojoreservation.domain.model.TechnicalExercise;
import es.um.calso.dojoreservation.domain.model.TrainingProposal;
import es.um.calso.dojoreservation.domain.model.Weapon;
import es.um.calso.dojoreservation.domain.port.AiProposalProvider;
import es.um.calso.dojoreservation.domain.port.AiServiceUnavailableException;
import es.um.calso.dojoreservation.domain.port.TrainingProposalRepository;
import es.um.calso.dojoreservation.infrastructure.persistence.InMemoryDojoRepository;

/**
 * Pruebas de colaboración de HU-03 con mocks de Mockito: se observa qué se pide al proveedor
 * de IA y qué llega al repositorio, no el estado guardado (eso lo comprueba el fake).
 */
class RequestAiProposalCollaborationTest {

    private final AiProposalProvider provider = mock(AiProposalProvider.class);
    private final TrainingProposalRepository repository = mock(TrainingProposalRepository.class);
    private final RequestAiProposalUseCase useCase = new RequestAiProposalUseCase(provider,
            new RegisterTrainingProposalUseCase(new InMemoryDojoRepository(), repository));

    // BDD-10: se pide la propuesta para la sesión elegida y se guarda con ese destino, no con el del JSON
    @Test
    void testGivenBalancedCombinedWhenRequestedForSes001ThenProviderIsAskedForThatSessionAndProposalSavedWithIt() {
        CombinedExercise combined = new CombinedExercise("Basic mixed training",
                new TechnicalExercise("BO basics", 15, Set.of(new Weapon("BO"))),
                new PhysicalExercise("Mobility", 15, Intensity.LOW));
        when(provider.proposalFor("DOJO-01", "SES-001"))
                .thenReturn(new ProposalDraft("PROP-IA-010", 30, List.of(combined)));

        useCase.requestFor("DOJO-01", "SES-001");

        ArgumentCaptor<TrainingProposal> saved = ArgumentCaptor.forClass(TrainingProposal.class);
        verify(provider).proposalFor("DOJO-01", "SES-001");
        verify(repository).save(saved.capture());
        assertAll(
                () -> assertEquals("DOJO-01", saved.getValue().dojoId()),
                () -> assertEquals("SES-001", saved.getValue().sessionId()),
                () -> assertEquals(List.of(combined), saved.getValue().exercises()));
    }

    // BDD-09: si el servicio no está disponible, no se intenta guardar nada
    @Test
    void testGivenUnavailableProviderWhenRequestedThenRepositoryIsNeverAskedToSave() {
        when(provider.proposalFor("DOJO-01", "SES-001"))
                .thenThrow(new AiServiceUnavailableException("AI service error: Invalid access"));

        useCase.requestFor("DOJO-01", "SES-001");

        verify(repository, never()).save(any());
    }
}
