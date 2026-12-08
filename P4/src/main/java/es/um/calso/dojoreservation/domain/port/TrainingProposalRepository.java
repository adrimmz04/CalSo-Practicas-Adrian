package es.um.calso.dojoreservation.domain.port;

import java.util.Optional;

import es.um.calso.dojoreservation.domain.model.TrainingProposal;

/** Puerto de almacenamiento de propuestas. Es independiente del catálogo de dojos. */
public interface TrainingProposalRepository {

    void save(TrainingProposal proposal);

    Optional<TrainingProposal> findById(String proposalId);
}
