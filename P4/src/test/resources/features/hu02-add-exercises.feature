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

  Scenario: BDD-05b - Reject a proposal whose exercises do not add up to its declared duration
    When the sensei registers proposal "PROP-MIX-005B" of 50 minutes for session "SES-001" with the exercises:
      | type      | description            | minutes | weapons | intensity |
      | TECHNICAL | Basic BO movements     | 25      | BO      |           |
      | PHYSICAL  | Low-intensity mobility | 20      |         | LOW       |
    Then the proposal is rejected with reason "EXERCISE_DURATION_MISMATCH"
    And proposal "PROP-MIX-005B" is not registered for session "SES-001"

  Scenario: BDD-05c - Reject a detailed proposal with an empty list of exercises
    When the sensei registers proposal "PROP-MIX-005C" of 45 minutes for session "SES-001" with an empty list of exercises
    Then the proposal is rejected with reason "EXERCISES_REQUIRED"
    And proposal "PROP-MIX-005C" is not registered for session "SES-001"

  Scenario: BDD-05d - Reject a proposal with an exercise of zero minutes
    When the sensei registers proposal "PROP-MIX-005D" of 45 minutes for session "SES-001" with the exercises:
      | type      | description            | minutes | weapons | intensity |
      | TECHNICAL | Basic BO movements     | 0       | BO      |           |
      | PHYSICAL  | Low-intensity mobility | 45      |         | LOW       |
    Then the proposal is rejected with reason "INVALID_EXERCISE_DURATION"
    And proposal "PROP-MIX-005D" is not registered for session "SES-001"

  Scenario: BDD-04 - Reject a technical exercise that requires a weapon the dojo does not have
    Given dojo "DOJO-01" has the weapon "KATANA"
    And dojo "DOJO-01" does not have the weapon "NUNCHAKU"
    When the sensei registers proposal "PROP-TEC-004" of 45 minutes for session "SES-001" with the exercises:
      | type      | description          | minutes | weapons  | intensity |
      | TECHNICAL | Nunchaku basic forms | 45      | NUNCHAKU |           |
    Then the proposal is rejected with reason "REQUIRED_WEAPON_UNAVAILABLE"
    And proposal "PROP-TEC-004" is not registered for session "SES-001"

  Scenario: BDD-05 - Reject a physical exercise whose intensity is not allowed for the level of the session
    When the sensei registers proposal "PROP-FIS-005" of 45 minutes for session "SES-001" with the exercises:
      | type     | description             | minutes | weapons | intensity |
      | PHYSICAL | High-intensity interval | 45      |         | HIGH      |
    Then the proposal is rejected with reason "INTENSITY_NOT_ALLOWED"
    And proposal "PROP-FIS-005" is not registered for session "SES-001"
