Feature: Add technical and physical exercises to a training proposal

  Background:
    Given dojo "DOJO-01" has the scheduled session "SES-001"
    And session "SES-001" of dojo "DOJO-01" is for level "BEGINNER" with a maximum of 60 minutes
    And dojo "DOJO-01" has the weapon "BO"

  Scenario: BDD-05a - Register a mixed proposal whose exercises fit the session
    When the sensei registers proposal "PROP-MIX-005A" of 45 minutes for session "SES-001" with the exercises:
      | type      | description            | minutes | weapons | intensity |
      | TECHNICAL | Basic BO movements     | 25      | BO      |           |
      | PHYSICAL  | Low-intensity mobility | 20      |         | LOW       |
    Then the proposal is accepted
    And proposal "PROP-MIX-005A" can be retrieved with 45 minutes for dojo "DOJO-01" and session "SES-001"
    And proposal "PROP-MIX-005A" has the exercises:
      | type      | minutes |
      | TECHNICAL | 25      |
      | PHYSICAL  | 20      |
