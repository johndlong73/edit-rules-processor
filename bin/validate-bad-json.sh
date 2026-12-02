#!/usr/bin/env bash
# Send malformed JSON to trigger an HTTP 400 response.
set -euo pipefail

curl -s -X POST http://localhost:8080/api/v1/applications/validate \
  -H 'Content-Type: application/json' \
  -d '{ this is not valid json }'
