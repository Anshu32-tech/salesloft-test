#!/bin/bash
# Exits non-zero on failure -- CodeDeploy treats a non-zero exit from a
# lifecycle hook as deployment failure, which triggers the auto-rollback
# configured in CodeDeployCreateTool (DEPLOYMENT_FAILURE event).

MAX_RETRIES=6
SLEEP_SECONDS=10

check_endpoint() {
  local url=$1
  local name=$2
  local attempt=1

  while [ $attempt -le $MAX_RETRIES ]; do
    status=$(curl -s -o /dev/null -w "%{http_code}" "$url" || echo "000")
    if [ "$status" == "200" ]; then
      echo "$name healthy (HTTP $status)"
      return 0
    fi
    echo "$name not ready yet (HTTP $status), attempt $attempt/$MAX_RETRIES..."
    sleep $SLEEP_SECONDS
    attempt=$((attempt + 1))
  done

  echo "ERROR: $name failed health check after $MAX_RETRIES attempts" >&2
  return 1
}

echo "Validating backend health..."
check_endpoint "http://localhost:8080/actuator/health" "backend" || exit 1

echo "Validating frontend..."
# Hits the frontend container directly on its bound port (127.0.0.1:8081,
# see docker-compose.prod.yml), bypassing Apache. Apache now correctly
# 301-redirects plain HTTP to HTTPS on :80 -- that's expected behavior,
# not a failure, but this check only ever accepted HTTP 200, so it was
# failing on Apache's own correct redirect rather than testing whether
# the frontend container itself is actually up.
check_endpoint "http://127.0.0.1:8081/" "frontend" || exit 1

echo "ValidateService passed -- deployment healthy."
exit 0
