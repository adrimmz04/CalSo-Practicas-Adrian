package es.um.calso.dojoreservation.infrastructure.ai;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import es.um.calso.dojoreservation.domain.model.Intensity;
import es.um.calso.dojoreservation.domain.model.PhysicalExercise;
import es.um.calso.dojoreservation.domain.model.ProposalDraft;
import es.um.calso.dojoreservation.domain.model.TechnicalExercise;
import es.um.calso.dojoreservation.domain.model.Weapon;

/**
 * Pruebas del adaptador JSON del proveedor de IA. La fuente de respuestas es un stub que
 * devuelve el texto literal del contrato: no se llama a ningún servicio real.
 */
class JsonAiProposalProviderTest {

    private static final String BDD_06_RESPONSE = """
            {
              "proposalId": "PROP-IA-001",
              "durationMinutes": 45,
              "exercises": [
                {"type": "TECHNICAL", "description": "Basic BO movements", "durationMinutes": 25, "requiredWeapons": ["BO"]},
                {"type": "PHYSICAL", "description": "Low-intensity mobility", "durationMinutes": 20, "intensity": "LOW"}
              ]
            }
            """;

    private static ProposalDraft translate(String response) {
        AiResponseSource stub = (dojoId, sessionId) -> response;
        return new JsonAiProposalProvider(stub).proposalFor("DOJO-01", "SES-001");
    }

    // BDD-06
    @Test
    void testGivenBdd06ReferenceJsonWhenTranslatedThenDraftKeepsIdDurationAndBothExercises() {
        ProposalDraft draft = translate(BDD_06_RESPONSE);

        assertAll(
                () -> assertEquals("PROP-IA-001", draft.proposalId()),
                () -> assertEquals(45, draft.durationMinutes()),
                () -> assertEquals(List.of(
                        new TechnicalExercise("Basic BO movements", 25, Set.of(new Weapon("BO"))),
                        new PhysicalExercise("Low-intensity mobility", 20, Intensity.LOW)), draft.exercises()));
    }
}
