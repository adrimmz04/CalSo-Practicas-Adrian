package es.um.calso.dojoreservation.acceptance;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import es.um.calso.dojoreservation.application.RegisterTrainingProposalUseCase;
import es.um.calso.dojoreservation.application.RequestAiProposalUseCase;
import es.um.calso.dojoreservation.application.RegistrationResult;
import es.um.calso.dojoreservation.domain.model.CombinedExercise;
import es.um.calso.dojoreservation.domain.model.Dojo;
import es.um.calso.dojoreservation.domain.model.Exercise;
import es.um.calso.dojoreservation.domain.model.Intensity;
import es.um.calso.dojoreservation.domain.model.PhysicalExercise;
import es.um.calso.dojoreservation.domain.model.TechnicalExercise;
import es.um.calso.dojoreservation.domain.model.TrainingLevel;
import es.um.calso.dojoreservation.domain.model.TrainingProposal;
import es.um.calso.dojoreservation.domain.model.TrainingSession;
import es.um.calso.dojoreservation.domain.model.Weapon;
import es.um.calso.dojoreservation.domain.port.DojoRepository;
import es.um.calso.dojoreservation.infrastructure.ai.JsonAiProposalProvider;
import es.um.calso.dojoreservation.infrastructure.persistence.InMemoryDojoRepository;
import es.um.calso.dojoreservation.infrastructure.persistence.InMemoryTrainingProposalRepository;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

/**
 * Pasos de aceptación de HU-01, HU-02 y HU-03. Solo traducen el escenario a llamadas al caso de uso
 * y comprueban el resultado; no contienen reglas de negocio.
 * Cucumber crea una instancia nueva por escenario, así que cada escenario parte de un
 * repositorio de propuestas vacío.
 */
public class RegisterProposalSteps {

    private final DojoRepository dojos = new InMemoryDojoRepository();
    private final InMemoryTrainingProposalRepository proposals = new InMemoryTrainingProposalRepository();
    private final RegisterTrainingProposalUseCase useCase = new RegisterTrainingProposalUseCase(dojos, proposals);
    /** Respuesta literal que el stub del proveedor de IA devuelve en el escenario (HU-03). */
    private String aiResponse;
    /** HU-03: adaptador JSON real alimentado por un stub que devuelve la respuesta literal del escenario. */
    private final RequestAiProposalUseCase aiUseCase =
            new RequestAiProposalUseCase(new JsonAiProposalProvider((dojoId, sessionId) -> aiResponse), useCase);

    private String selectedDojoId;
    private RegistrationResult result;

    @Given("dojo {string} has the scheduled session {string}")
    public void dojoHasTheScheduledSession(String dojoId, String sessionId) {
        assertTrue(dojos.findById(dojoId).flatMap(dojo -> dojo.findSessionById(sessionId)).isPresent(),
                "The catalog must contain session " + sessionId + " in dojo " + dojoId);
        selectedDojoId = dojoId;
    }

    @When("the sensei registers proposal {string} of {int} minutes for session {string}")
    public void theSenseiRegistersProposal(String proposalId, int minutes, String sessionId) {
        result = useCase.register(selectedDojoId, sessionId, proposalId, minutes);
    }

    @Then("the proposal is accepted")
    public void theProposalIsAccepted() {
        assertTrue(result.isAccepted());
    }

    @Then("proposal {string} can be retrieved with {int} minutes for dojo {string} and session {string}")
    public void proposalCanBeRetrieved(String proposalId, int minutes, String dojoId, String sessionId) {
        TrainingProposal stored = proposals.findById(proposalId).orElseThrow();
        assertAll(
                () -> assertEquals(minutes, stored.durationMinutes()),
                () -> assertEquals(dojoId, stored.dojoId()),
                () -> assertEquals(sessionId, stored.sessionId()));
    }

    @Then("the proposal is rejected with reason {string}")
    public void theProposalIsRejectedWithReason(String reason) {
        assertAll(
                () -> assertFalse(result.isAccepted()),
                () -> assertEquals(Optional.of(reason), result.rejectionReason().map(Enum::name)));
    }

    @Then("proposal {string} is not registered for session {string}")
    public void proposalIsNotRegisteredForSession(String proposalId, String sessionId) {
        assertTrue(proposals.findById(proposalId)
                        .filter(proposal -> proposal.sessionId().equals(sessionId))
                        .isEmpty(),
                "Proposal " + proposalId + " must not be registered for session " + sessionId);
    }

    // HU-02: propuestas detalladas con ejercicios

    @Given("session {string} of dojo {string} is for level {string} with a maximum of {int} minutes")
    public void sessionIsForLevelWithMaximum(String sessionId, String dojoId, String level, int maximumMinutes) {
        TrainingSession session = catalogDojo(dojoId).findSessionById(sessionId).orElseThrow();
        assertAll(
                () -> assertEquals(TrainingLevel.valueOf(level), session.level()),
                () -> assertEquals(maximumMinutes, session.maximumDurationMinutes()));
    }

    @Given("dojo {string} has the weapon {string}")
    public void dojoHasTheWeapon(String dojoId, String weapon) {
        assertTrue(catalogDojo(dojoId).weapons().contains(new Weapon(weapon)),
                "Dojo " + dojoId + " must have " + weapon);
    }

    @Given("dojo {string} does not have the weapon {string}")
    public void dojoDoesNotHaveTheWeapon(String dojoId, String weapon) {
        assertFalse(catalogDojo(dojoId).weapons().contains(new Weapon(weapon)),
                "Dojo " + dojoId + " must not have " + weapon);
    }

    @When("the sensei registers proposal {string} of {int} minutes for session {string} with the exercises:")
    public void theSenseiRegistersProposalWithTheExercises(String proposalId, int minutes, String sessionId,
                                                           DataTable exercises) {
        List<Exercise> content = exercises.asMaps().stream().map(RegisterProposalSteps::toExercise).toList();
        result = useCase.registerDetailed(selectedDojoId, sessionId, proposalId, minutes, content);
    }

    @When("the sensei registers proposal {string} of {int} minutes for session {string} with an empty list of exercises")
    public void theSenseiRegistersProposalWithAnEmptyListOfExercises(String proposalId, int minutes, String sessionId) {
        result = useCase.registerDetailed(selectedDojoId, sessionId, proposalId, minutes, List.of());
    }

    @Then("proposal {string} has the exercises:")
    public void proposalHasTheExercises(String proposalId, DataTable exercises) {
        List<String> expected = exercises.asMaps().stream()
                .map(row -> row.get("type") + " " + row.get("minutes"))
                .toList();
        List<String> stored = proposals.findById(proposalId).orElseThrow().exercises().stream()
                .map(exercise -> typeOf(exercise) + " " + exercise.durationMinutes())
                .toList();
        assertEquals(expected, stored);
    }

    // HU-03: propuestas sugeridas por un asistente de IA

    @Given("the AI provider responds with:")
    public void theAiProviderRespondsWith(String response) {
        aiResponse = response;
    }

    @When("the sensei requests an AI proposal for session {string}")
    public void theSenseiRequestsAnAiProposalForSession(String sessionId) {
        result = aiUseCase.requestFor(selectedDojoId, sessionId);
    }

    @Then("no proposal is registered for session {string}")
    public void noProposalIsRegisteredForSession(String sessionId) {
        assertTrue(proposals.findBySession(selectedDojoId, sessionId).isEmpty(),
                "Session " + sessionId + " must have no registered proposals");
    }

    private Dojo catalogDojo(String dojoId) {
        return dojos.findById(dojoId).orElseThrow();
    }

    /** Traduce una fila de la tabla Gherkin (type, description, minutes, weapons, intensity) a un ejercicio. */
    private static Exercise toExercise(Map<String, String> row) {
        String description = row.get("description");
        int minutes = Integer.parseInt(row.get("minutes"));
        if ("TECHNICAL".equals(row.get("type"))) {
            return new TechnicalExercise(description, minutes, weaponsOf(row.get("weapons")));
        }
        return new PhysicalExercise(description, minutes, Intensity.valueOf(row.get("intensity")));
    }

    private static Set<Weapon> weaponsOf(String names) {
        if (names == null || names.isBlank()) {
            return Set.of();
        }
        return Arrays.stream(names.split(",")).map(String::trim).map(Weapon::new).collect(Collectors.toSet());
    }

    private static String typeOf(Exercise exercise) {
        if (exercise instanceof CombinedExercise) {
            return "COMBINED";
        }
        return exercise instanceof TechnicalExercise ? "TECHNICAL" : "PHYSICAL";
    }
}
