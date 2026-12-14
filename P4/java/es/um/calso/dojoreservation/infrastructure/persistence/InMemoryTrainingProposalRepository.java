package es.um.calso.dojoreservation.infrastructure.persistence;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import es.um.calso.dojoreservation.domain.model.TrainingProposal;
import es.um.calso.dojoreservation.domain.port.TrainingProposalRepository;

/** Almacenamiento en memoria de las propuestas aceptadas. */
public final class InMemoryTrainingProposalRepository implements TrainingProposalRepository {

    private final Map<String, TrainingProposal> proposals = new LinkedHashMap<>();

    @Override
    public void save(TrainingProposal proposal) {
        proposals.put(proposal.id(), proposal);
    }

    @Override
    public Optional<TrainingProposal> findById(String proposalId) {
        return Optional.ofNullable(proposals.get(proposalId));
    }

    @Override
    public List<TrainingProposal> findBySession(String dojoId, String sessionId) {
        return proposals.values().stream()
                .filter(proposal -> proposal.dojoId().equals(dojoId) && proposal.sessionId().equals(sessionId))
                .toList();
    }
}
