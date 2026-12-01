#!/bin/sh
# Valida el inventario de dientes: formato, campos obligatorios y que la prueba
# que cita cada entrada exista de verdad.
set -eu
exec python3 - "$@" <<'PY'
import sys, pathlib
try:
    import yaml
except ImportError:
    print("dientes: falta PyYAML", file=sys.stderr); sys.exit(1)

root = pathlib.Path(".").resolve()
inv = root / "dientes.yaml"
if not inv.exists():
    print("dientes: no hay inventario, nada que validar"); sys.exit(0)

data = yaml.safe_load(inv.read_text(encoding="utf-8")) or {}
entries = data.get("dientes") or []
if not isinstance(entries, list):
    print("dientes: 'dientes' debe ser una lista", file=sys.stderr); sys.exit(1)

obligatorios = ("requisito", "revision_ratificada", "ratificado_por",
                "ratificado_el", "prueba", "valor_esperado")
fallos, vistos = [], set()
for i, e in enumerate(entries, 1):
    if not isinstance(e, dict):
        fallos.append(f"entrada {i}: no es un mapa"); continue
    for campo in obligatorios:
        if not e.get(campo):
            fallos.append(f"entrada {i} ({e.get('requisito','?')}): falta '{campo}'")
    req = e.get("requisito")
    if req in vistos:
        fallos.append(f"requisito repetido: {req}")
    vistos.add(req)
    prueba = e.get("prueba")
    if isinstance(prueba, str) and prueba and not (root / prueba).exists():
        fallos.append(f"{req}: la prueba '{prueba}' no existe")

if fallos:
    print("dientes: inventario invalido", file=sys.stderr)
    for f in fallos:
        print("  - " + f, file=sys.stderr)
    sys.exit(1)
print(f"dientes: inventario valido ({len(entries)} entradas)")
PY
