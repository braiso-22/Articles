#!/bin/sh
# Detecta ficheros de prueba eliminados y pruebas desactivadas sin motivo.
# No detecta todos los casos retirados dentro de un fichero.
set -eu
BASE=${SDD_BASE:-}
CAND=${SDD_CANDIDATE:-HEAD}
[ -n "$BASE" ] || { echo "pruebas-desaparecidas: falta SDD_BASE" >&2; exit 1; }
fallo=0

borradas=$(git diff --diff-filter=D --name-only "$BASE" "$CAND" | grep -E '(Test\.kt|\.test\.(ts|js))$' || true)
if [ -n "$borradas" ]; then
  echo "pruebas-desaparecidas: se han eliminado ficheros de prueba:" >&2
  printf '%s\n' "$borradas" >&2
  fallo=1
fi

desactivadas=$(git diff "$BASE" "$CAND" -- '*.kt' '*.ts' '*.js' \
  | grep -E '^\+' | grep -E '@Ignore|@Disabled|\.skip\(|it\.skip|describe\.skip' \
  | grep -vi 'motivo\|reason\|porque' || true)
if [ -n "$desactivadas" ]; then
  echo "pruebas-desaparecidas: pruebas desactivadas sin motivo escrito:" >&2
  printf '%s\n' "$desactivadas" >&2
  fallo=1
fi

[ "$fallo" -eq 0 ] && echo "pruebas-desaparecidas: sin hallazgos"
exit "$fallo"
