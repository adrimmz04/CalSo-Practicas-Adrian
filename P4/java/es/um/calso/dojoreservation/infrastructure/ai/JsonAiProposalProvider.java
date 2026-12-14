package es.um.calso.dojoreservation.infrastructure.ai;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import es.um.calso.dojoreservation.domain.model.CombinedExercise;
import es.um.calso.dojoreservation.domain.model.Exercise;
import es.um.calso.dojoreservation.domain.model.Intensity;
import es.um.calso.dojoreservation.domain.model.PhysicalExercise;
import es.um.calso.dojoreservation.domain.model.ProposalDraft;
import es.um.calso.dojoreservation.domain.model.TechnicalExercise;
import es.um.calso.dojoreservation.domain.model.Weapon;
import es.um.calso.dojoreservation.domain.port.AiProposalProvider;
import es.um.calso.dojoreservation.domain.port.AiServiceUnavailableException;
import es.um.calso.dojoreservation.domain.port.InvalidAiResponseException;

/**
 * Adaptador del puerto {@link AiProposalProvider}: traduce el JSON del asistente de IA (CA-03.1)
 * a una {@link ProposalDraft} del dominio. Es la única clase que conoce Jackson.
 * Distingue un error comunicado por el servicio (no disponible) de un documento que no cumple
 * el contrato (respuesta inválida), y nunca repara ni completa la respuesta.
 * En un COMBINED la duración la fijan sus dos partes (CA-03.4); el dominio la calcula sumándolas.
 */
public class JsonAiProposalProvider implements AiProposalProvider {

    private final AiResponseSource source;
    private final ObjectMapper mapper = new ObjectMapper();

    public JsonAiProposalProvider(AiResponseSource source) {
        this.source = Objects.requireNonNull(source, "AI response source is required");
    }

    @Override
    public ProposalDraft proposalFor(String dojoId, String sessionId) {
        JsonNode root = parse(fetch(dojoId, sessionId));
        if (root.has("error")) {
            throw new AiServiceUnavailableException("AI service error: " + root.get("error").asText());
        }
        List<Exercise> exercises = new ArrayList<>();
        JsonNode exerciseNodes = required(root, "exercises");
        if (!exerciseNodes.isArray()) {
            throw new InvalidAiResponseException("Field exercises must be an array");
        }
        for (JsonNode exercise : exerciseNodes) {
            exercises.add(toExercise(exercise));
        }
        return new ProposalDraft(required(root, "proposalId").asText(),
                required(root, "durationMinutes").asInt(), exercises);
    }

    private String fetch(String dojoId, String sessionId) {
        try {
            return source.fetchProposal(dojoId, sessionId);
        } catch (RuntimeException e) {
            throw new AiServiceUnavailableException("AI service did not answer", e);
        }
    }

    private JsonNode parse(String response) {
        try {
            JsonNode root = mapper.readTree(response);
            if (root == null || !root.isObject()) {
                throw new InvalidAiResponseException("AI response is not a JSON object");
            }
            return root;
        } catch (JsonProcessingException e) {
            throw new InvalidAiResponseException("AI response is not valid JSON", e);
        }
    }

    private static Exercise toExercise(JsonNode node) {
        String type = required(node, "type").asText();
        return switch (type) {
            case "TECHNICAL" -> technical(node);
            case "PHYSICAL" -> physical(node);
            case "COMBINED" -> new CombinedExercise(required(node, "description").asText(),
                    technical(required(node, "technical")), physical(required(node, "physical")));
            default -> throw new InvalidAiResponseException("Unknown exercise type: " + type);
        };
    }

    private static TechnicalExercise technical(JsonNode node) {
        return new TechnicalExercise(required(node, "description").asText(),
                required(node, "durationMinutes").asInt(), weapons(required(node, "requiredWeapons")));
    }

    private static PhysicalExercise physical(JsonNode node) {
        return new PhysicalExercise(required(node, "description").asText(),
                required(node, "durationMinutes").asInt(), intensity(required(node, "intensity")));
    }

    private static Set<Weapon> weapons(JsonNode node) {
        if (!node.isArray()) {
            throw new InvalidAiResponseException("Field requiredWeapons must be an array");
        }
        Set<Weapon> weapons = new HashSet<>();
        node.forEach(weapon -> weapons.add(new Weapon(weapon.asText())));
        return weapons;
    }

    private static Intensity intensity(JsonNode node) {
        try {
            return Intensity.valueOf(node.asText());
        } catch (IllegalArgumentException e) {
            throw new InvalidAiResponseException("Unknown intensity: " + node.asText(), e);
        }
    }

    private static JsonNode required(JsonNode node, String field) {
        JsonNode value = node.get(field);
        if (value == null || value.isNull()) {
            throw new InvalidAiResponseException("Missing field " + field);
        }
        return value;
    }
}
