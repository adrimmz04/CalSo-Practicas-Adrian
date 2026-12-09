package es.um.calso.dojoreservation.infrastructure.ai;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import es.um.calso.dojoreservation.domain.model.Exercise;
import es.um.calso.dojoreservation.domain.model.Intensity;
import es.um.calso.dojoreservation.domain.model.PhysicalExercise;
import es.um.calso.dojoreservation.domain.model.ProposalDraft;
import es.um.calso.dojoreservation.domain.model.TechnicalExercise;
import es.um.calso.dojoreservation.domain.model.Weapon;
import es.um.calso.dojoreservation.domain.port.AiProposalProvider;

/**
 * Adaptador del puerto {@link AiProposalProvider}: traduce el JSON del asistente de IA (CA-03.1)
 * a una {@link ProposalDraft} del dominio. Es la única clase que conoce Jackson.
 */
public class JsonAiProposalProvider implements AiProposalProvider {

    private final AiResponseSource source;
    private final ObjectMapper mapper = new ObjectMapper();

    public JsonAiProposalProvider(AiResponseSource source) {
        this.source = Objects.requireNonNull(source, "AI response source is required");
    }

    @Override
    public ProposalDraft proposalFor(String dojoId, String sessionId) {
        try {
            JsonNode root = mapper.readTree(source.fetchProposal(dojoId, sessionId));
            List<Exercise> exercises = new ArrayList<>();
            for (JsonNode exercise : root.get("exercises")) {
                exercises.add(toExercise(exercise));
            }
            return new ProposalDraft(root.get("proposalId").asText(), root.get("durationMinutes").asInt(), exercises);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Unreadable AI response", e);
        }
    }

    private static Exercise toExercise(JsonNode node) {
        String description = node.get("description").asText();
        int minutes = node.get("durationMinutes").asInt();
        if ("TECHNICAL".equals(node.get("type").asText())) {
            Set<Weapon> weapons = new HashSet<>();
            node.get("requiredWeapons").forEach(weapon -> weapons.add(new Weapon(weapon.asText())));
            return new TechnicalExercise(description, minutes, weapons);
        }
        return new PhysicalExercise(description, minutes, Intensity.valueOf(node.get("intensity").asText()));
    }
}
