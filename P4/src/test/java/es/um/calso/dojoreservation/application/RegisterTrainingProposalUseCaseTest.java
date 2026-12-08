package es.um.calso.dojoreservation.application;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import es.um.calso.dojoreservation.infrastructure.persistence.InMemoryDojoRepository;

/**
 * Pruebas del caso de uso de registro de propuestas (HU-01).
 * La sesión SES-001 (DOJO-01, máximo 60 minutos) procede del catálogo entregado.
 */
class RegisterTrainingProposalUseCaseTest {

    // BDD-01a
    @Test
    void testGivenScheduledSessionOf60MinutesWhenRegister45MinuteProposalThenAccepted() {
        RegisterTrainingProposalUseCase useCase = new RegisterTrainingProposalUseCase(new InMemoryDojoRepository());

        boolean accepted = useCase.register("DOJO-01", "SES-001", "PROP-001", 45);

        assertTrue(accepted);
    }
}
