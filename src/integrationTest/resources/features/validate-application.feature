Feature: Validate a FAFSA application
  A parsed application returns 200 and a ValidationResult.

  Scenario: Valid application
    When the client submits this application
      """
      {
        "studentInfo": {
          "firstName": "Jane",
          "lastName": "Smith",
          "ssn": "123456789",
          "dateOfBirth": "2003-05-15"
        },
        "dependencyStatus": "dependent",
        "maritalStatus": "single",
        "household": {
          "numberInHousehold": 4,
          "numberInCollege": 1
        },
        "income": {
          "studentIncome": 5000,
          "parentIncome": 65000
        },
        "stateOfResidence": "CA"
      }
      """
    Then the response status is 200
    And the application is valid
    And there are no violations

  Scenario: Invalid application
    When the client submits this application
      """
      {
        "studentInfo": {
          "firstName": "John",
          "lastName": "Doe",
          "ssn": "invalid",
          "dateOfBirth": "2015-01-01"
        },
        "dependencyStatus": "dependent",
        "maritalStatus": "married",
        "household": {
          "numberInHousehold": 2,
          "numberInCollege": 5
        },
        "income": {
          "studentIncome": -1000
        },
        "stateOfResidence": "XX"
      }
      """
    Then the response status is 200
    And the application is invalid
    And the violations are
      | ruleCode | message                                                                   | fieldPath                 |
      | E001     | Student must be at least 14 years old                                    | studentInfo.dateOfBirth   |
      | E002     | SSN format is invalid. Must be 9 digits (optionally separated by dashes) | studentInfo.ssn           |
      | E003     | Parent income is required when the student is dependent                  | income.parentIncome       |
      | E004     | Income values cannot be negative                                          | income.studentIncome      |
      | E005     | Number in college cannot exceed number in household                      | household.numberInCollege |
      | E006     | State code must be a valid US state abbreviation                         | stateOfResidence          |
      | E007     | Spouse information is required when marital status is married            | spouseInfo                |
