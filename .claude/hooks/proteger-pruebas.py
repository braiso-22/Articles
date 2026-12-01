#!/usr/bin/env python3
"""Pide confirmacion antes de editar una prueba protegida, un caso ratificado
o el propio inventario de dientes."""
import json
import os
import sys
from pathlib import Path

try:
    payload = json.load(sys.stdin)
    root = Path(os.environ.get("CLAUDE_PROJECT_DIR", ".")).resolve()
    raw = (payload.get("tool_input") or {}).get("file_path")
    if not isinstance(raw, str) or not raw:
        sys.exit(0)

    target = Path(raw)
    if not target.is_absolute():
        target = root / target
    target = target.resolve()

    try:
        rel = target.relative_to(root).as_posix()
    except ValueError:
        sys.exit(0)  # fuera del repositorio

    inventory = root / "dientes.yaml"
    protected = rel.startswith(("cases/",)) or target == inventory

    if not protected and inventory.exists():
        known = set()
        try:
            import yaml
            entries = yaml.safe_load(inventory.read_text(encoding="utf-8")) or {}
        except Exception as exc:
            print(f"No se pudo leer dientes.yaml: {exc}", file=sys.stderr)
            sys.exit(2)
        for entry in (entries.get("dientes") or []):
            if not isinstance(entry, dict):
                continue
            item = entry.get("prueba")
            if isinstance(item, str) and item:
                known.add(item.lstrip("./"))
        protected = rel in known

    if protected:
        print(json.dumps({"hookSpecificOutput": {
            "hookEventName": "PreToolUse",
            "permissionDecision": "ask",
            "permissionDecisionReason": (
                "Revisar la edicion de " + rel +
                ". Si cambia una regla ratificada, el camino es la skill cambiar-regla."
            ),
        }}))
except Exception as error:
    print(error, file=sys.stderr)
    sys.exit(2)
