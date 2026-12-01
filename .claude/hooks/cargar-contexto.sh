#!/bin/sh
# Carga la constitución y el relevo al empezar, al reanudar y tras compactar.
cd "$CLAUDE_PROJECT_DIR" || exit 0
for f in docs/constitucion.md docs/relevo.md; do
  [ -f "$f" ] && { echo "===== $f ====="; cat "$f"; echo; }
done
exit 0
