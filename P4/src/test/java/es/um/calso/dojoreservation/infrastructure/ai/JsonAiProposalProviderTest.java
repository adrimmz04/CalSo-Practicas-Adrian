package es.um.calso.dojoreservation.infrastructure.ai;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import es.um.calso.dojoreservation.domain.model.CombinedExercise;
import es.um.calso.dojoreservation.domain.model.Intensity;
import es.um.calso.dojoreservation.domain.model.PhysicalExercise;
import es.um.calso.dojoreservation.domain.model.ProposalDraft;
import es.um.calso.dojoreservation.domain.model.TechnicalExercise;
import es.um.calso.dojoreservation.domain.model.Weapon;
import es.um.calso.dojoreservation.domain.port.AiServiceUnavailableException;
import es.um.calso.dojoreservation.domain.port.InvalidAiResponseException;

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

    /** JSON de referencia de BDD-10 y BDD-13 (combinado 15/15). */
    private static final String BDD_10_RESPONSE = """
            {
              "proposalId": "PROP-IA-010",
              "durationMinutes": 30,
              "exercises": [{
                "type": "COMBINED",
                "description": "Basic mixed training",
                "durationMinutes": 30,
                "technical": {
                  "description": "BO basics",
                  "durationMinutes": 15,
                  "requiredWeapons": ["BO"]
                },
                "physical": {
                  "description": "Mobility",
                  "durationMinutes": 15,
                  "intensity": "LOW"
                }
              }]
            }
            """;

    /** Respuesta literal de BDD-08: falta el nombre de la propiedad exercises antes del objeto COMBINED. */
    private static final String BDD_08_MALFORMED_RESPONSE = """
            {
              "proposalId": "PROP-IA-010",
              "durationMinutes": 30,
              {
                "type": "COMBINED",
                "description": "Basic mixed training",
                "durationMinutes": 30,
                "technical": {
                  "description": "BO basics",
                  "durationMinutes": 15,
                  "requiredWeapons": ["BO"]
                },
                "physical": {
                  "description": "Mobility",
                  "durationMinutes": 15,
                  "intensity": "LOW"
                }
              }
            }
            """;

    /** Respuesta literal de BDD-09: error de acceso comunicado por el proveedor. */
    private static final String BDD_09_ERROR_RESPONSE = """
            {"error": "Invalid access"}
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

    // BDD-10: el tipo COMBINED se traduce con sus partes técnica y física
    @Test
    void testGivenBdd10CombinedJsonWhenTranslatedThenDraftHasOneCombinedWithBothParts() {
        ProposalDraft draft = translate(BDD_10_RESPONSE);

        assertAll(
                () -> assertEquals("PROP-IA-010", draft.proposalId()),
                () -> assertEquals(30, draft.durationMinutes()),
                () -> assertEquals(List.of(new CombinedExercise("Basic mixed training",
                        new TechnicalExercise("BO basics", 15, Set.of(new Weapon("BO"))),
                        new PhysicalExercise("Mobility", 15, Intensity.LOW))), draft.exercises()));
    }

    // BDD-08: el documento no es JSON analizable y no se repara
    @Test
    void testGivenBdd08MalformedJsonWhenTranslatedThenInvalidResponse() {
        assertThrows(InvalidAiResponseException.class, () -> translate(BDD_08_MALFORMED_RESPONSE));
    }

    // BDD-09: un error comunicado por el proveedor no es una propuesta incompleta
    @Test
    void testGivenBdd09AccessErrorWhenTranslatedThenServiceUnavailableAndNotInvalidResponse() {
        assertThrows(AiServiceUnavailableException.class, () -> translate(BDD_09_ERROR_RESPONSE));
    }

    // CA-03.2: si el proveedor no responde, el servicio no está disponible
    @Test
    void testGivenSourceThatFailsWhenTranslatedThenServiceUnavailable() {
        AiResponseSource failing = (dojoId, sessionId) -> {
            throw new IllegalStateException("Connection refused");
        };
        JsonAiProposalProvider provider = new JsonAiProposalProvider(failing);

        assertThrows(AiServiceUnavailableException.class, () -> provider.proposalFor("DOJO-01", "SES-001"));
    }

    // CA-03.1: JSON bien formado pero sin los campos obligatorios o con valores no admitidos
    @ParameterizedTest
    @ValueSource(strings = {
        "{\"proposalId\": \"PROP-IA-X\", \"durationMinutes\": 30}",
        "{\"proposalId\": \"PROP-IA-X\", \"durationMinutes\": 30, \"exercises\": [{\"type\": \"YOGA\", \"description\": \"Stretching\", \"durationMinutes\": 30}]}",
        "{\"proposalId\": \"PROP-IA-X\", \"durationMinutes\": 30, \"exercises\": [{\"type\": \"PHYSICAL\", \"description\": \"Run\", \"durationMinutes\": 30, \"intensity\": \"EXTREME\"}]}"
    })
    void testGivenWellFormedJsonThatBreaksTheContractWhenTranslatedThenInvalidResponse(String response) {
        assertThrows(InvalidAiResponseException.class, () -> translate(response));
    }
}
