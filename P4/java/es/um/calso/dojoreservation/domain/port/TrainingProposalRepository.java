package es.um.calso.dojoreservation.domain.port;

import java.util.List;
import java.util.Optional;

import es.um.calso.dojoreservation.domain.model.TrainingProposal;

/** Puerto de almacenamiento de propuestas. Es independiente del catálogo de dojos. */
public interface TrainingProposalRepository {

    void save(TrainingProposal proposal);

    Optional<TrainingProposal> findById(String proposalId);

    /** Propuestas registradas para una sesión concreta de un dojo. */
    List<TrainingProposal> findBySession(String dojoId, String sessionId);
}
