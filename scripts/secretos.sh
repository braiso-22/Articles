#!/bin/sh
# Busqueda basica de secretos en los ficheros versionados.
# Es un suelo, no un techo: lo que toca es sustituirlo por gitleaks.
set -eu
patrones='(ghp_|gho_|ghs_|github_pat_)[A-Za-z0-9_]{20,}|AKIA[0-9A-Z]{16}|-----BEGIN (RSA |EC |OPENSSH )?PRIVATE KEY-----|xox[baprs]-[A-Za-z0-9-]{10,}'
hallazgos=$(git ls-files -z \
  | xargs -0 grep -InE "$patrones" 2>/dev/null \
  | grep -v '^scripts/secretos.sh:' || true)
if [ -n "$hallazgos" ]; then
  echo "secretos: posibles credenciales en el repositorio" >&2
  printf '%s\n' "$hallazgos" >&2
  exit 1
fi
echo "secretos: sin hallazgos"
