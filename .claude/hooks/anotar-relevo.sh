#!/bin/sh
# Regenera la seccion "Punto de trabajo" de docs/relevo.md con lo que se puede
# saber sin el agente.
cd "$CLAUDE_PROJECT_DIR" || exit 0
target_file=docs/relevo.md
[ -f "$target_file" ] || exit 0

awk '/^## Punto de trabajo/ {exit} {print}' "$target_file" > "$target_file.tmp"
{
  echo "## Punto de trabajo"
  echo
  echo "Anotado: $(date '+%Y-%m-%d %H:%M')"
  echo "Rama: $(git branch --show-current 2>/dev/null)"
  echo "Último commit: $(git log -1 --format='%h %s' 2>/dev/null)"
  echo
  echo "Ficheros sin confirmar:"
  git status --short -- . ":!$target_file.tmp" 2>/dev/null
  echo
  echo "Tareas sin marcar:"
  grep -Hn -- '- \[ \]' openspec/changes/*/tasks.md 2>/dev/null
} >> "$target_file.tmp"
mv "$target_file.tmp" "$target_file"
exit 0
