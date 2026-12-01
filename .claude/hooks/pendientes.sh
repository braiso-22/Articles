#!/bin/sh
# Avisa si quedan tareas sin marcar en los cambios abiertos. No impide parar.
cd "$CLAUDE_PROJECT_DIR" || exit 0
pending=$(grep -h -- '- \[ \]' openspec/changes/*/tasks.md openspec/changes/*/tareas.md 2>/dev/null | grep -vc -e '(aplazada:' -e '(espera:')
if [ "${pending:-0}" -gt 0 ]; then
  echo "{\"systemMessage\": \"Quedan $pending tareas sin marcar. Mira docs/relevo.md.\"}"
fi
exit 0
