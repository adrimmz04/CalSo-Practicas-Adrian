package es.um.calso.dojoreservation.domain.port;

import es.um.calso.dojoreservation.domain.model.ProposalDraft;

/**
 * Puerto de salida hacia el asistente de IA que sugiere propuestas para una sesión programada.
 * El dominio no conoce el formato de la respuesta: lo traduce el adaptador de infraestructura.
 */
@FunctionalInterface
public interface AiProposalProvider {

    ProposalDraft proposalFor(String dojoId, String sessionId);
}
