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

  Scenario: BDD-08 - Reject a malformed response of the AI provider without repairing it
    Given the AI provider responds with:
      """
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
      """
    When the sensei requests an AI proposal for session "SES-001"
    Then the proposal is rejected with reason "EXTERNAL_RESPONSE_INVALID"
    And no proposal is registered for session "SES-001"

  Scenario: BDD-09 - Report that the AI service is unavailable when it answers with an access error
    Given the AI provider responds with:
      """
      {"error": "Invalid access"}
      """
    When the sensei requests an AI proposal for session "SES-001"
    Then the proposal is rejected with reason "AI_SERVICE_UNAVAILABLE"
    And no proposal is registered for session "SES-001"

  Scenario: BDD-10 - Accept an AI proposal with a balanced combined exercise
    Given the AI provider responds with:
      """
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
      """
    When the sensei requests an AI proposal for session "SES-001"
    Then the proposal is accepted
    And proposal "PROP-IA-010" can be retrieved with 30 minutes for dojo "DOJO-01" and session "SES-001"
    And proposal "PROP-IA-010" has the exercises:
      | type     | minutes |
      | COMBINED | 30      |

  Scenario: BDD-11 - Reject a combined exercise whose technical part requires a weapon the dojo does not have
    Given dojo "DOJO-01" does not have the weapon "NUNCHAKU"
    And the AI provider responds with:
      """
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
            "requiredWeapons": ["NUNCHAKU"]
          },
          "physical": {
            "description": "Mobility",
            "durationMinutes": 15,
            "intensity": "LOW"
          }
        }]
      }
      """
    When the sensei requests an AI proposal for session "SES-001"
    Then the proposal is rejected with reason "REQUIRED_WEAPON_UNAVAILABLE"
    And proposal "PROP-IA-010" is not registered for session "SES-001"

  Scenario: BDD-12 - Reject a combined exercise whose physical part is too intense for the level of the session
    Given the AI provider responds with:
      """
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
            "intensity": "HIGH"
          }
        }]
      }
      """
    When the sensei requests an AI proposal for session "SES-001"
    Then the proposal is rejected with reason "INTENSITY_NOT_ALLOWED"
    And proposal "PROP-IA-010" is not registered for session "SES-001"

  Scenario: BDD-13d - Reject a combined exercise whose technical part is below 40 percent of its time
    Given the AI provider responds with:
      """
      {
        "proposalId": "PROP-IA-010",
        "durationMinutes": 30,
        "exercises": [{
          "type": "COMBINED",
          "description": "Basic mixed training",
          "durationMinutes": 30,
          "technical": {
            "description": "BO basics",
            "durationMinutes": 11,
            "requiredWeapons": ["BO"]
          },
          "physical": {
            "description": "Mobility",
            "durationMinutes": 19,
            "intensity": "LOW"
          }
        }]
      }
      """
    When the sensei requests an AI proposal for session "SES-001"
    Then the proposal is rejected with reason "COMBINED_EXERCISE_UNBALANCED"
    And proposal "PROP-IA-010" is not registered for session "SES-001"
