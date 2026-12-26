#!/usr/bin/env bash
# Starts each server, runs its client, then stops the server.
# Run from the repository root after: mvn clean install
set -euo pipefail
pid=""
trap '[ -n "$pid" ] && kill "$pid" 2>/dev/null || true' EXIT

run() { # module, class prefix, port
  echo "=== $1 ==="
  mvn -q -B -pl "$1" exec:java -Dexec.mainClass="tasks.$1.${2}Server" &
  pid=$!
  for _ in $(seq 60); do
    (echo > "/dev/tcp/localhost/$3") 2>/dev/null && break
    sleep 1
  done
  mvn -q -B -pl "$1" exec:java -Dexec.mainClass="tasks.$1.${2}Client"
  kill "$pid"; wait "$pid" 2>/dev/null || true
  pid=""
}

run soap Soap 8081
run rest Rest 8080
run graphql GraphQL 8082
run grpc Grpc 50051
echo "All four examples ran successfully."
