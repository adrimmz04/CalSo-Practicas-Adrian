package es.um.calso.dojoreservation.application;

import java.util.Objects;

import es.um.calso.dojoreservation.domain.model.RejectionReason;
import es.um.calso.dojoreservation.domain.model.TrainingProposal;
import es.um.calso.dojoreservation.domain.model.TrainingSession;
import es.um.calso.dojoreservation.domain.port.DojoRepository;
import es.um.calso.dojoreservation.domain.port.TrainingProposalRepository;

/**
 * Caso de uso HU-01: registrar una propuesta para una sesión ya programada.
 * El dojo se consulta en el catálogo y la sesión se localiza dentro de ese dojo.
 */
public class RegisterTrainingProposalUseCase {

    private final DojoRepository dojoRepository;
    private final TrainingProposalRepository proposalRepository;

    public RegisterTrainingProposalUseCase(DojoRepository dojoRepository,
                                           TrainingProposalRepository proposalRepository) {
        this.dojoRepository = Objects.requireNonNull(dojoRepository, "Dojo repository is required");
        this.proposalRepository = Objects.requireNonNull(proposalRepository, "Proposal repository is required");
    }

    public boolean register(String dojoId, String sessionId, String proposalId, int durationMinutes) {
        TrainingSession session = dojoRepository.findById(dojoId)
                .orElseThrow()
                .findSessionById(sessionId)
                .orElseThrow();
        boolean accepted = durationMinutes > 0 && durationMinutes <= session.maximumDurationMinutes();
        if (accepted) {
            proposalRepository.save(new TrainingProposal(proposalId, dojoId, sessionId, durationMinutes));
        }
        return accepted;
    }

    public RegistrationResult registerWithOutcome(String dojoId, String sessionId, String proposalId,
                                                  int durationMinutes) {
        TrainingSession session = dojoRepository.findById(dojoId)
                .orElseThrow()
                .findSessionById(sessionId)
                .orElseThrow();
        if (durationMinutes <= 0) {
            return RegistrationResult.rejected(RejectionReason.INVALID_PROPOSAL_DURATION);
        }
        if (durationMinutes > session.maximumDurationMinutes()) {
            return RegistrationResult.rejected(RejectionReason.PROPOSAL_EXCEEDS_AVAILABLE_DURATION);
        }
        proposalRepository.save(new TrainingProposal(proposalId, dojoId, sessionId, durationMinutes));
        return RegistrationResult.accepted();
    }
}
