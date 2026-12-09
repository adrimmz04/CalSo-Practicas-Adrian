Feature: Request and evaluate training proposals suggested by an AI assistant

  Background:
    Given dojo "DOJO-01" has the scheduled session "SES-001"
    And session "SES-001" of dojo "DOJO-01" is for level "BEGINNER" with a maximum of 60 minutes
    And dojo "DOJO-01" has the weapon "BO"

  Scenario: BDD-06 - Accept an AI proposal with technical and physical exercises that fits the session
    Given the AI provider responds with:
      """
      {
        "proposalId": "PROP-IA-001",
        "durationMinutes": 45,
        "exercises": [
          {"type": "TECHNICAL", "description": "Basic BO movements", "durationMinutes": 25, "requiredWeapons": ["BO"]},
          {"type": "PHYSICAL", "description": "Low-intensity mobility", "durationMinutes": 20, "intensity": "LOW"}
        ]
      }
      """
    When the sensei requests an AI proposal for session "SES-001"
    Then the proposal is accepted
    And proposal "PROP-IA-001" can be retrieved with 45 minutes for dojo "DOJO-01" and session "SES-001"
    And proposal "PROP-IA-001" has the exercises:
      | type      | minutes |
      | TECHNICAL | 25      |
      | PHYSICAL  | 20      |

  Scenario: BDD-07 - Reject an AI proposal that exceeds the duration of the session before checking its intensity
    Given the AI provider responds with:
      """
      {
        "proposalId": "PROP-IA-002",
        "durationMinutes": 75,
        "exercises": [
          {"type": "PHYSICAL", "description": "High-intensity interval", "durationMinutes": 75, "intensity": "HIGH"}
        ]
      }
      """
    When the sensei requests an AI proposal for session "SES-001"
    Then the proposal is rejected with reason "PROPOSAL_EXCEEDS_AVAILABLE_DURATION"
    And proposal "PROP-IA-002" is not registered for session "SES-001"
