#!/usr/bin/env bash
# Validate a FAFSA application that passes all 7 edit rules (E001–E007).
set -euo pipefail

curl -s -X POST http://localhost:8080/api/v1/applications/validate \
  -H 'Content-Type: application/json' \
  -d '{
    "studentInfo": {
      "firstName": "Jane",
      "lastName": "Smith",
      "ssn": "123-45-6789",
      "dateOfBirth": "2003-05-15"
    },
    "dependencyStatus": "dependent",
    "maritalStatus": "single",
    "household": { "numberInHousehold": 4, "numberInCollege": 1 },
    "income": { "studentIncome": 5000, "parentIncome": 65000 },
    "stateOfResidence": "CA"
  }'
