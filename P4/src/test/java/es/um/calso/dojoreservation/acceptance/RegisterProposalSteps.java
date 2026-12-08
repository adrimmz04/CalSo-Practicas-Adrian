package es.um.calso.dojoreservation.acceptance;

import io.cucumber.java.PendingException;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

/**
 * Pasos de aceptación de HU-01. Solo traducen el escenario a llamadas al caso de uso
 * y comprueban el resultado; no contienen reglas de negocio.
 */
public class RegisterProposalSteps {

    @Given("dojo {string} has the scheduled session {string}")
    public void dojoHasTheScheduledSession(String dojoId, String sessionId) {
        throw new PendingException("Retrieve the scheduled session from the dojo catalog");
    }

    @When("the sensei registers proposal {string} of {int} minutes for session {string}")
    public void theSenseiRegistersProposal(String proposalId, int minutes, String sessionId) {
        throw new PendingException("Register the proposal through the use case");
    }

    @Then("the proposal is accepted")
    public void theProposalIsAccepted() {
        throw new PendingException("Check that the proposal is accepted");
    }

    @Then("proposal {string} can be retrieved with {int} minutes for dojo {string} and session {string}")
    public void proposalCanBeRetrieved(String proposalId, int minutes, String dojoId, String sessionId) {
        throw new PendingException("Check retrieval with dojoId and sessionId");
    }
}
