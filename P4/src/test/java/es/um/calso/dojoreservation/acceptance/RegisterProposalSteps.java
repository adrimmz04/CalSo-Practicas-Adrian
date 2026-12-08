package es.um.calso.dojoreservation.acceptance;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import es.um.calso.dojoreservation.application.RegisterTrainingProposalUseCase;
import es.um.calso.dojoreservation.application.RegistrationResult;
import es.um.calso.dojoreservation.domain.model.TrainingProposal;
import es.um.calso.dojoreservation.domain.port.DojoRepository;
import es.um.calso.dojoreservation.infrastructure.persistence.InMemoryDojoRepository;
import es.um.calso.dojoreservation.infrastructure.persistence.InMemoryTrainingProposalRepository;
import io.cucumber.java.PendingException;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

/**
 * Pasos de aceptación de HU-01. Solo traducen el escenario a llamadas al caso de uso
 * y comprueban el resultado; no contienen reglas de negocio.
 * Cucumber crea una instancia nueva por escenario, así que cada escenario parte de un
 * repositorio de propuestas vacío.
 */
public class RegisterProposalSteps {

    private final DojoRepository dojos = new InMemoryDojoRepository();
    private final InMemoryTrainingProposalRepository proposals = new InMemoryTrainingProposalRepository();
    private final RegisterTrainingProposalUseCase useCase = new RegisterTrainingProposalUseCase(dojos, proposals);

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
        throw new PendingException("Check the exact rejection reason");
    }

    @Then("proposal {string} is not registered for session {string}")
    public void proposalIsNotRegisteredForSession(String proposalId, String sessionId) {
        throw new PendingException("Check that the proposal was not stored");
    }
}
