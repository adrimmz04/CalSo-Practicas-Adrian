package es.um.calso.dojoreservation.application;

import java.util.List;
import java.util.Objects;

import es.um.calso.dojoreservation.domain.model.Dojo;
import es.um.calso.dojoreservation.domain.model.Exercise;
import es.um.calso.dojoreservation.domain.model.TrainingProposal;
import es.um.calso.dojoreservation.domain.model.TrainingSession;
import es.um.calso.dojoreservation.domain.port.DojoRepository;
import es.um.calso.dojoreservation.domain.port.TrainingProposalRepository;

/**
 * Caso de uso HU-01 y HU-02: registrar una propuesta para una sesión ya programada.
 * El dojo se consulta en el catálogo y la sesión se localiza dentro de ese dojo.
 * Las reglas de admisión pertenecen al dominio ({@link TrainingProposal}); el caso de uso
 * solo localiza la sesión, traduce el veredicto y guarda las propuestas aceptadas.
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
     * Registra una propuesta básica, sin ejercicios especificados (HU-01).
     */
    public RegistrationResult register(String dojoId, String sessionId, String proposalId, int durationMinutes) {
        TrainingSession session = scheduledSession(catalogDojo(dojoId), sessionId);
        TrainingProposal proposal = new TrainingProposal(proposalId, dojoId, sessionId, durationMinutes);
        return proposal.rejectionReasonFor(session)
                .map(RegistrationResult::rejected)
                .orElseGet(() -> accept(proposal));
    }

    /**
     * Registra una propuesta detallada, con su lista de ejercicios (HU-02).
     */
    public RegistrationResult registerDetailed(String dojoId, String sessionId, String proposalId,
                                               int durationMinutes, List<Exercise> exercises) {
        Dojo dojo = catalogDojo(dojoId);
        TrainingSession session = scheduledSession(dojo, sessionId);
        TrainingProposal proposal = new TrainingProposal(proposalId, dojoId, sessionId, durationMinutes, exercises);
        return proposal.detailedRejectionReasonFor(session, dojo.weapons())
                .map(RegistrationResult::rejected)
                .orElseGet(() -> accept(proposal));
    }

    private Dojo catalogDojo(String dojoId) {
        return dojoRepository.findById(dojoId).orElseThrow();
    }

    private static TrainingSession scheduledSession(Dojo dojo, String sessionId) {
        return dojo.findSessionById(sessionId).orElseThrow();
    }

    private RegistrationResult accept(TrainingProposal proposal) {
        proposalRepository.save(proposal);
        return RegistrationResult.accepted();
    }
}
