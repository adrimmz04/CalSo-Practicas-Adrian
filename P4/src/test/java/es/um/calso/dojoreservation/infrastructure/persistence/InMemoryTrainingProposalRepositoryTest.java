package es.um.calso.dojoreservation.infrastructure.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import es.um.calso.dojoreservation.domain.model.TrainingProposal;

/**
 * Prueba de clase del fake en memoria del puerto TrainingProposalRepository: lo que se guarda
 * se puede consultar por sesión de destino, como exigen BDD-08 y BDD-09 («ninguna propuesta
 * registrada para SES-001»).
 */
class InMemoryTrainingProposalRepositoryTest {

    private final InMemoryTrainingProposalRepository repository = new InMemoryTrainingProposalRepository();

    @Test
    void testGivenProposalsForTwoSessionsWhenQueryBySessionThenReturnsOnlyThoseOfThatSession() {
        TrainingProposal forSes001 = new TrainingProposal("PROP-A", "DOJO-01", "SES-001", 45);
        TrainingProposal forSes002 = new TrainingProposal("PROP-B", "DOJO-01", "SES-002", 30);
        repository.save(forSes001);
        repository.save(forSes002);

        assertEquals(List.of(forSes001), repository.findBySession("DOJO-01", "SES-001"));
    }

    @Test
    void testGivenNoProposalsWhenQueryBySessionThenEmpty() {
        assertTrue(repository.findBySession("DOJO-01", "SES-001").isEmpty());
    }

    @Test
    void testGivenProposalForSameSessionIdInAnotherDojoWhenQueryBySessionThenNotIncluded() {
        repository.save(new TrainingProposal("PROP-C", "DOJO-02", "SES-001", 30));

        assertTrue(repository.findBySession("DOJO-01", "SES-001").isEmpty());
    }
}
