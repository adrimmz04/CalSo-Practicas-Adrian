package es.um.calso.dojoreservation.application;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import es.um.calso.dojoreservation.domain.model.Exercise;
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

    /**
     * Registra la propuesta si la sesión programada la admite. La regla de admisión
     * pertenece al dominio ({@link TrainingProposal#rejectionReasonFor}); el caso de uso
     * solo localiza la sesión, traduce el veredicto y guarda las propuestas aceptadas.
     */
    public RegistrationResult register(String dojoId, String sessionId, String proposalId, int durationMinutes) {
        TrainingSession session = dojoRepository.findById(dojoId)
                .orElseThrow()
                .findSessionById(sessionId)
                .orElseThrow();
        TrainingProposal proposal = new TrainingProposal(proposalId, dojoId, sessionId, durationMinutes);
        Optional<RejectionReason> rejectionReason = proposal.rejectionReasonFor(session);
        if (rejectionReason.isPresent()) {
            return RegistrationResult.rejected(rejectionReason.get());
        }
        proposalRepository.save(proposal);
        return RegistrationResult.accepted();
    }

    /**
     * Registra una propuesta detallada, con su lista de ejercicios.
     */
    public RegistrationResult registerDetailed(String dojoId, String sessionId, String proposalId,
                                               int durationMinutes, List<Exercise> exercises) {
        TrainingSession session = dojoRepository.findById(dojoId)
                .orElseThrow()
                .findSessionById(sessionId)
                .orElseThrow();
        TrainingProposal proposal = new TrainingProposal(proposalId, dojoId, sessionId, durationMinutes, exercises);
        Optional<RejectionReason> rejectionReason = proposal.rejectionReasonFor(session);
        if (rejectionReason.isPresent()) {
            return RegistrationResult.rejected(rejectionReason.get());
        }
        proposalRepository.save(proposal);
        return RegistrationResult.accepted();
    }
}
