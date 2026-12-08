package es.um.calso.dojoreservation.application;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import es.um.calso.dojoreservation.domain.model.TrainingProposal;
import es.um.calso.dojoreservation.infrastructure.persistence.InMemoryDojoRepository;
import es.um.calso.dojoreservation.infrastructure.persistence.InMemoryTrainingProposalRepository;

/**
 * Pruebas del caso de uso de registro de propuestas (HU-01).
 * La sesión SES-001 (DOJO-01, máximo 60 minutos) procede del catálogo entregado.
 * El repositorio de propuestas en memoria actúa como fake con estado: permite
 * comprobar que lo registrado se puede recuperar.
 */
class RegisterTrainingProposalUseCaseTest {

    private final InMemoryTrainingProposalRepository proposals = new InMemoryTrainingProposalRepository();
    private final RegisterTrainingProposalUseCase useCase =
            new RegisterTrainingProposalUseCase(new InMemoryDojoRepository(), proposals);

    // BDD-01a
    @Test
    void testGivenScheduledSessionOf60MinutesWhenRegister45MinuteProposalThenAccepted() {
        boolean accepted = useCase.register("DOJO-01", "SES-001", "PROP-001", 45);

        assertTrue(accepted);
    }

    // BDD-01a
    @Test
    void testGivenScheduledSessionOf60MinutesWhenRegister45MinuteProposalThenItCanBeRetrievedWithDojoAndSession() {
        useCase.register("DOJO-01", "SES-001", "PROP-001", 45);

        TrainingProposal stored = proposals.findById("PROP-001").orElseThrow();

        assertAll(
                () -> assertEquals("PROP-001", stored.id()),
                () -> assertEquals("DOJO-01", stored.dojoId()),
                () -> assertEquals("SES-001", stored.sessionId()),
                () -> assertEquals(45, stored.durationMinutes()));
    }

    // BDD-03
    @Test
    void testGivenScheduledSessionOf60MinutesWhenRegisterZeroMinuteProposalThenRejectedAndNotStored() {
        boolean accepted = useCase.register("DOJO-01", "SES-001", "PROP-003", 0);

        assertAll(
                () -> assertFalse(accepted),
                () -> assertTrue(proposals.findById("PROP-003").isEmpty()));
    }
}
