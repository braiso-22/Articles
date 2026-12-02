#!/bin/sh
# Si el candidato cambia codigo de producto sin tocar la especificacion ni un
# cambio de OpenSpec, exige una linea "Sin-especificacion: <motivo>" en algun
# commit del rango. No juzga si el motivo es bueno.
set -eu
BASE=${SDD_BASE:-}
CAND=${SDD_CANDIDATE:-HEAD}
[ -n "$BASE" ] || { echo "spec-y-codigo: falta SDD_BASE; no cuenta como aprobado" >&2; exit 1; }

codigo=$(git diff --name-only "$BASE" "$CAND" -- server/ app/ core/ | head -1)
[ -n "$codigo" ] || { echo "spec-y-codigo: sin cambios de codigo, nada que comprobar"; exit 0; }

spec=$(git diff --name-only "$BASE" "$CAND" -- openspec/ cases/ adr/ | head -1)
[ -n "$spec" ] && { echo "spec-y-codigo: el candidato toca codigo y especificacion"; exit 0; }

# Acepta la linea con tilde y sin ella. Las dos formas van como alternativas
# literales, no como clase de caracteres: con el locale sin definir —como corre
# la CI— la "o" acentuada ocupa dos bytes y una clase casa solo uno, asi que
# '[oó]' nunca llegaba a casar la forma acentuada. 'Ón' esta porque -i tampoco
# pliega mayusculas multibyte sin locale. Ver docs/aprendizajes.md.
if git log --format=%B "$BASE..$CAND" | grep -qiE '^Sin-especificaci(on|ón|Ón):'; then
  echo "spec-y-codigo: cambio sin especificacion, con motivo declarado"
  exit 0
fi

echo "spec-y-codigo: el candidato cambia codigo sin tocar openspec/ y sin una linea 'Sin-especificación: <motivo>' (con tilde o sin ella)" >&2
exit 1
