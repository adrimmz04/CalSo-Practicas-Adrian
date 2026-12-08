package es.um.calso.dojoreservation.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import es.um.calso.dojoreservation.domain.model.Exercise;
import es.um.calso.dojoreservation.domain.model.Intensity;
import es.um.calso.dojoreservation.domain.model.PhysicalExercise;
import es.um.calso.dojoreservation.domain.model.TechnicalExercise;
import es.um.calso.dojoreservation.domain.model.TrainingProposal;
import es.um.calso.dojoreservation.domain.model.Weapon;
import es.um.calso.dojoreservation.domain.port.TrainingProposalRepository;
import es.um.calso.dojoreservation.infrastructure.persistence.InMemoryDojoRepository;

/**
 * Prueba de colaboración: el repositorio de propuestas es un mock (Mockito) para observar
 * la interacción del caso de uso con el puerto, no el estado guardado. Las reglas y el
 * catálogo de dojos son los reales.
 */
class RegisterTrainingProposalCollaborationTest {

    private final TrainingProposalRepository repository = mock(TrainingProposalRepository.class);
    private final RegisterTrainingProposalUseCase useCase =
            new RegisterTrainingProposalUseCase(new InMemoryDojoRepository(), repository);

    // BDD-05a: la propuesta aceptada se entrega al puerto una sola vez y con todo su contenido
    @Test
    void testGivenAdmissibleMixedProposalWhenRegisterThenRepositorySavesExactlyThatProposalOnce() {
        List<Exercise> exercises = List.of(
                new TechnicalExercise("Basic BO movements", 25, Set.of(new Weapon("BO"))),
                new PhysicalExercise("Low-intensity mobility", 20, Intensity.LOW));

        useCase.registerDetailed("DOJO-01", "SES-001", "PROP-MIX-005A", 45, exercises);

        ArgumentCaptor<TrainingProposal> saved = ArgumentCaptor.forClass(TrainingProposal.class);
        verify(repository).save(saved.capture());
        assertEquals(new TrainingProposal("PROP-MIX-005A", "DOJO-01", "SES-001", 45, exercises), saved.getValue());
    }

    // BDD-04: una propuesta rechazada no llega a guardarse
    @Test
    void testGivenProposalRequiringUnavailableWeaponWhenRegisterThenRepositoryIsNeverAskedToSave() {
        List<Exercise> exercises = List.of(
                new TechnicalExercise("Nunchaku basic forms", 45, Set.of(new Weapon("NUNCHAKU"))));

        useCase.registerDetailed("DOJO-01", "SES-001", "PROP-TEC-004", 45, exercises);

        verify(repository, never()).save(any());
    }
}
