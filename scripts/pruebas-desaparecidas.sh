#!/bin/sh
# Detecta ficheros de prueba eliminados y pruebas desactivadas sin motivo.
# No detecta todos los casos retirados dentro de un fichero.
#
# Una baja puede ser legítima: si se retira el código, sus pruebas se van con
# él. Lo que no puede es pasar en silencio. Se justifica con una línea
#
#   Bajas-de-prueba: <motivo>
#
# en el mensaje de alguno de los commits del candidato — la misma exigencia que
# ya tenía una prueba desactivada: motivo escrito, donde se lea al revisar.
set -eu
BASE=${SDD_BASE:-}
CAND=${SDD_CANDIDATE:-HEAD}
[ -n "$BASE" ] || { echo "pruebas-desaparecidas: falta SDD_BASE" >&2; exit 1; }
fallo=0

borradas=$(git diff --diff-filter=D --name-only "$BASE" "$CAND" | grep -E '(Test\.kt|\.test\.(ts|js))$' || true)
if [ -n "$borradas" ]; then
  # El motivo puede ocupar varias lineas: se recoge hasta la primera en blanco.
  motivo=$(git log --format=%B "$BASE..$CAND" | awk '
    /^[Bb]ajas-de-prueba:/ {
      sub(/^[Bb]ajas-de-prueba:[ \t]*/, "")
      capturando = 1
      if ($0 != "") print
      next
    }
    capturando && $0 ~ /^[ \t]*$/ { capturando = 0; next }
    capturando { print }
  ' || true)
  if [ -n "$motivo" ]; then
    echo "pruebas-desaparecidas: $(printf '%s\n' "$borradas" | wc -l | tr -d ' ') baja(s) justificada(s):"
    printf '%s\n' "$borradas" | sed 's/^/  - /'
    echo "  motivo declarado:"
    printf '%s\n' "$motivo" | sed 's/^/    /'
  else
    echo "pruebas-desaparecidas: se han eliminado ficheros de prueba:" >&2
    printf '%s\n' "$borradas" | sed 's/^/  /' >&2
    echo "" >&2
    echo "Si la baja es legítima, escribe el motivo en el mensaje del commit:" >&2
    echo "  Bajas-de-prueba: <por qué ya no hay nada que vigilar>" >&2
    fallo=1
  fi
fi

desactivadas=$(git diff "$BASE" "$CAND" -- '*.kt' '*.ts' '*.js' \
  | grep -E '^\+' | grep -E '@Ignore|@Disabled|\.skip\(|it\.skip|describe\.skip' \
  | grep -vi 'motivo\|reason\|porque' || true)
if [ -n "$desactivadas" ]; then
  echo "pruebas-desaparecidas: pruebas desactivadas sin motivo escrito:" >&2
  printf '%s\n' "$desactivadas" >&2
  fallo=1
fi

[ "$fallo" -eq 0 ] && echo "pruebas-desaparecidas: sin hallazgos sin justificar"
exit "$fallo"
