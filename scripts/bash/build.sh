#!/usr/bin/env bash
set -euo pipefail

# A pasta do projeto é descoberta a partir da localização deste script
# (scripts/bash/), então o build funciona de qualquer diretório.
PROJECT_DIR="$(cd "$(dirname "$0")/../.." && pwd)"
cd "$PROJECT_DIR"

mvn clean package
