#!/usr/bin/env python3
"""Pide confirmacion antes de tocar una prueba protegida, un caso ratificado
o el propio inventario de dientes.

Cubre dos caminos:

  * Edit / Write, por el `file_path` de la herramienta. Exacto.
  * Bash, mirando el texto del comando. **Aproximado**: un comando de shell
    puede escribir en un fichero de mil maneras y aqui solo se reconocen las
    habituales. Lo que no se reconoce, pasa. La garantia de verdad no es este
    hook, es la CI (`scripts/pruebas-desaparecidas.sh`) y leer el diff.

Se anadio el camino de Bash el 2026-12-02, despues de editar una prueba
protegida con un `cat >>` sin que saltara nada.
"""
import json
import os
import re
import sys
from pathlib import Path


def protegidos(root: Path) -> set:
    """Rutas protegidas, relativas a la raiz y en formato posix."""
    rutas = {"dientes.yaml"}
    inventario = root / "dientes.yaml"
    if inventario.exists():
        try:
            import yaml
            datos = yaml.safe_load(inventario.read_text(encoding="utf-8")) or {}
        except Exception as exc:
            print(f"No se pudo leer dientes.yaml: {exc}", file=sys.stderr)
            sys.exit(2)
        for entrada in (datos.get("dientes") or []):
            if isinstance(entrada, dict):
                prueba = entrada.get("prueba")
                if isinstance(prueba, str) and prueba:
                    rutas.add(prueba.lstrip("./"))
    casos = root / "cases"
    if casos.is_dir():
        for fichero in casos.rglob("*"):
            if fichero.is_file():
                rutas.add(fichero.relative_to(root).as_posix())
    return rutas


def pedir(motivo: str) -> None:
    print(json.dumps({"hookSpecificOutput": {
        "hookEventName": "PreToolUse",
        "permissionDecision": "ask",
        "permissionDecisionReason": motivo,
    }}))
    sys.exit(0)


# Comandos que pueden escribir. No es una lista cerrada ni puede serlo.
ESCRITURA = re.compile(
    r"(>>?\s*[^|&;]*)"                      # redireccion a fichero
    r"|\btee\b"
    r"|\bsed\b[^|;]*\s-[a-zA-Z]*i"          # sed -i
    r"|\bperl\b[^|;]*\s-[a-zA-Z]*i"
    r"|\b(rm|mv|cp|install|truncate|patch|shred|ln)\b"
    r"|\b(python3?|perl|ruby|node|awk)\b"   # interpretes: pueden escribir
    r"|\bgit\s+(checkout|restore|apply|rm|mv|stash)\b"
)


def main() -> None:
    payload = json.load(sys.stdin)
    root = Path(os.environ.get("CLAUDE_PROJECT_DIR", ".")).resolve()
    entrada = payload.get("tool_input") or {}

    # --- camino exacto: Edit / Write -------------------------------------
    raw = entrada.get("file_path")
    if isinstance(raw, str) and raw:
        destino = Path(raw)
        if not destino.is_absolute():
            destino = root / destino
        try:
            rel = destino.resolve().relative_to(root).as_posix()
        except ValueError:
            return  # fuera del repositorio
        if rel in protegidos(root) or rel.startswith("cases/"):
            pedir(
                f"Revisar la edicion de {rel}. Si cambia una regla ratificada, "
                "el camino es la skill cambiar-regla."
            )
        return

    # --- camino aproximado: Bash -----------------------------------------
    comando = entrada.get("command")
    if not isinstance(comando, str) or not comando:
        return
    if not ESCRITURA.search(comando):
        return  # parece solo lectura

    for rel in sorted(protegidos(root)):
        nombre = rel.rsplit("/", 1)[-1]
        if rel in comando or nombre in comando:
            pedir(
                f"Este comando nombra {rel}, que esta protegido, y parece que "
                "puede escribir. Revisar antes de ejecutarlo: si cambia una "
                "regla ratificada, el camino es la skill cambiar-regla."
            )
    if "cases/" in comando:
        pedir(
            "Este comando nombra cases/, que esta protegido, y parece que "
            "puede escribir. Revisar antes de ejecutarlo."
        )


try:
    main()
except Exception as error:
    print(error, file=sys.stderr)
    sys.exit(2)
