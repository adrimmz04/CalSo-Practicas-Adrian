package es.um.calso.dojoreservation.application;

import java.util.Objects;

import es.um.calso.dojoreservation.domain.model.ProposalDraft;
import es.um.calso.dojoreservation.domain.model.RejectionReason;
import es.um.calso.dojoreservation.domain.port.AiProposalProvider;
import es.um.calso.dojoreservation.domain.port.AiServiceUnavailableException;
import es.um.calso.dojoreservation.domain.port.InvalidAiResponseException;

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

    /**
     * Pide la propuesta y la registra. Una respuesta inválida o un servicio no disponible se
     * traducen a su motivo de rechazo y no producen ningún registro.
     */
    public RegistrationResult requestFor(String dojoId, String sessionId) {
        ProposalDraft draft;
        try {
            draft = provider.proposalFor(dojoId, sessionId);
        } catch (InvalidAiResponseException e) {
            return RegistrationResult.rejected(RejectionReason.EXTERNAL_RESPONSE_INVALID);
        } catch (AiServiceUnavailableException e) {
            return RegistrationResult.rejected(RejectionReason.AI_SERVICE_UNAVAILABLE);
        }
        return registration.registerDetailed(dojoId, sessionId, draft.proposalId(), draft.durationMinutes(),
                draft.exercises());
    }
}
