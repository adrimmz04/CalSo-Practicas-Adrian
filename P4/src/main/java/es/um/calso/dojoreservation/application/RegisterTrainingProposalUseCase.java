package es.um.calso.dojoreservation.application;

import java.util.Objects;

import es.um.calso.dojoreservation.domain.model.TrainingSession;
import es.um.calso.dojoreservation.domain.port.DojoRepository;

/**
 * Caso de uso HU-01: registrar una propuesta para una sesión ya programada.
 * El dojo se consulta en el catálogo y la sesión se localiza dentro de ese dojo.
 */
public class RegisterTrainingProposalUseCase {

    private final DojoRepository dojoRepository;

    public RegisterTrainingProposalUseCase(DojoRepository dojoRepository) {
        this.dojoRepository = Objects.requireNonNull(dojoRepository, "Dojo repository is required");
    }

    public boolean register(String dojoId, String sessionId, String proposalId, int durationMinutes) {
        TrainingSession session = dojoRepository.findById(dojoId)
                .orElseThrow()
                .findSessionById(sessionId)
                .orElseThrow();
        return durationMinutes <= session.maximumDurationMinutes();
    }
}
