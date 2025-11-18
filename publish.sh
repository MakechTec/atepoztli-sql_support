#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd -P)"
REPO_ROOT="$(cd "$(dirname "$0")" && pwd -P)"
GRADLEW="$REPO_ROOT/gradlew"

if [ ! -x "$GRADLEW" ]; then
  echo "Gradle wrapper no encontrado en: $GRADLEW"
  exit 1
fi

PROJECT="${1:-sql_support_specifications}"

if [ ! -d "$REPO_ROOT/$PROJECT" ]; then
  echo "Subproyecto no válido: $PROJECT"
  exit 1
fi

export CODEARTIFACT_AUTH_TOKEN=`aws codeartifact get-authorization-token --domain makech-technology --domain-owner 879381274336 --region us-east-2 --query authorizationToken --output text`

"$GRADLEW" -p "$REPO_ROOT/$PROJECT" clean build publish
