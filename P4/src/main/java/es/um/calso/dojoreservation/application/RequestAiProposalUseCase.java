package es.um.calso.dojoreservation.application;

import java.util.Objects;

import es.um.calso.dojoreservation.domain.model.ProposalDraft;
import es.um.calso.dojoreservation.domain.port.AiProposalProvider;

/**
 * Caso de uso HU-03: solicitar una propuesta al asistente de IA para la sesión elegida por el
 * sensei y registrarla con las mismas reglas que una propuesta detallada (HU-02).
 * El dojo y la sesión de destino salen de la selección del sensei, no de la respuesta externa.
 */
public class RequestAiProposalUseCase {

    private final AiProposalProvider provider;
    private final RegisterTrainingProposalUseCase registration;

    public RequestAiProposalUseCase(AiProposalProvider provider, RegisterTrainingProposalUseCase registration) {
        this.provider = Objects.requireNonNull(provider, "AI provider is required");
        this.registration = Objects.requireNonNull(registration, "Registration use case is required");
    }

    public RegistrationResult requestFor(String dojoId, String sessionId) {
        ProposalDraft draft = provider.proposalFor(dojoId, sessionId);
        return registration.registerDetailed(dojoId, sessionId, draft.proposalId(), draft.durationMinutes(),
                draft.exercises());
    }
}
