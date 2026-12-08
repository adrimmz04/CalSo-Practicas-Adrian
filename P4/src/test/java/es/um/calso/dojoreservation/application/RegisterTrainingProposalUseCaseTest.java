package es.um.calso.dojoreservation.application;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import es.um.calso.dojoreservation.domain.model.RejectionReason;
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
        RegistrationResult result = useCase.register("DOJO-01", "SES-001", "PROP-001", 45);

        assertTrue(result.isAccepted());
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
        RegistrationResult result = useCase.register("DOJO-01", "SES-001", "PROP-003", 0);

        assertAll(
                () -> assertFalse(result.isAccepted()),
                () -> assertTrue(proposals.findById("PROP-003").isEmpty()));
    }

    // BDD-02 (75, partición de exceso) y BDD-02b (61, valor inmediatamente superior al máximo)
    @ParameterizedTest(name = "{0}: {1} minutos en una sesión de 60")
    @CsvSource({"PROP-002, 75", "PROP-007, 61"})
    void testGivenScheduledSessionOf60MinutesWhenRegisterLongerProposalThenRejectedAndNotStored(
            String proposalId, int minutes) {
        RegistrationResult result = useCase.register("DOJO-01", "SES-001", proposalId, minutes);

        assertAll(
                () -> assertFalse(result.isAccepted()),
                () -> assertTrue(proposals.findById(proposalId).isEmpty()));
    }

    // BDD-03: el rechazo debe comunicar su motivo
    @Test
    void testGivenScheduledSessionOf60MinutesWhenRegisterZeroMinuteProposalThenRejectedWithInvalidProposalDuration() {
        RegistrationResult result = useCase.register("DOJO-01", "SES-001", "PROP-003", 0);

        assertAll(
                () -> assertFalse(result.isAccepted()),
                () -> assertEquals(Optional.of(RejectionReason.INVALID_PROPOSAL_DURATION), result.rejectionReason()),
                () -> assertTrue(proposals.findById("PROP-003").isEmpty()));
    }

    // BDD-02: el rechazo debe comunicar su motivo
    @Test
    void testGivenScheduledSessionOf60MinutesWhenRegister75MinuteProposalThenRejectedWithExceedsAvailableDuration() {
        RegistrationResult result = useCase.register("DOJO-01", "SES-001", "PROP-002", 75);

        assertAll(
                () -> assertFalse(result.isAccepted()),
                () -> assertEquals(Optional.of(RejectionReason.PROPOSAL_EXCEEDS_AVAILABLE_DURATION),
                        result.rejectionReason()),
                () -> assertTrue(proposals.findById("PROP-002").isEmpty()));
    }
}
