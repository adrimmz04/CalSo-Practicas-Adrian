package es.um.calso.dojoreservation.domain.model;

import java.util.List;

/**
 * Propuesta tal como la sugiere un proveedor externo: todavía sin dojo ni sesión de destino,
 * que los decide el sensei al solicitarla.
 */
public record ProposalDraft(String proposalId, int durationMinutes, List<Exercise> exercises) {

    public ProposalDraft {
        exercises = List.copyOf(exercises);
    }
}
