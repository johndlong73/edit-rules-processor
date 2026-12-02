#!/usr/bin/env bash
# Validate a FAFSA application that triggers all 7 edit rules (E001–E007).
# On a clock set to 2026-12-01 this returns violations for E001 through E007.
set -euo pipefail

curl -s -X POST http://localhost:8080/api/v1/applications/validate \
  -H 'Content-Type: application/json' \
  -d '{
    "studentInfo": {
      "firstName": "John",
      "lastName": "Doe",
      "ssn": "invalid",
      "dateOfBirth": "2015-01-01"
    },
    "dependencyStatus": "dependent",
    "maritalStatus": "married",
    "household": { "numberInHousehold": 2, "numberInCollege": 5 },
    "income": { "studentIncome": -1000 },
    "stateOfResidence": "XX"
  }'
