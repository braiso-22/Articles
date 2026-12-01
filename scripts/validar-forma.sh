#!/bin/sh
# Comprueba la forma de los artefactos propios del proyecto (los de OpenSpec los
# valida "openspec validate --strict"): que cada intencion y cada tabla de casos
# tengan identificador, y que los enlaces internos apunten a ficheros existentes.
set -eu
exec python3 - <<'PY'
import pathlib, re, sys

root = pathlib.Path(".").resolve()
fallos = []

for f in sorted(root.glob("intentions/*.md")):
    if not re.match(r"INT-\d+\.md$", f.name):
        fallos.append(f"{f.relative_to(root)}: el nombre deberia ser INT-<numero>.md")

for f in sorted(root.glob("cases/*.md")):
    if not re.match(r"[A-Z]{2,4}-\d+\.md$", f.name):
        fallos.append(f"{f.relative_to(root)}: el nombre deberia ser <ID>.md (p.ej. FR-001.md)")
    txt = f.read_text(encoding="utf-8")
    if "Ratificado por:" not in txt:
        fallos.append(f"{f.relative_to(root)}: falta la linea 'Ratificado por:'")

for f in sorted(root.glob("adr/*.md")):
    if not re.match(r"ADR-\d+.*\.md$", f.name):
        fallos.append(f"{f.relative_to(root)}: el nombre deberia empezar por ADR-<numero>")

# Enlaces relativos de los documentos propios. Un enlace vale si resuelve
# respecto al fichero o respecto a la raiz del repositorio. Los comentarios
# HTML no cuentan.
COMENTARIO = re.compile(r"<!--.*?-->", re.S)
BLOQUE = re.compile(r"```.*?```", re.S)
CODIGO = re.compile(r"`[^`\n]*`")

def limpiar(texto):
    for patron in (COMENTARIO, BLOQUE, CODIGO):
        texto = patron.sub("", texto)
    return texto

for f in sorted(list(root.glob("docs/**/*.md")) + list(root.glob("intentions/*.md"))):
    texto = limpiar(f.read_text(encoding="utf-8"))
    for m in re.finditer(r"\]\((?!https?://|#|mailto:)([^)\s]+)\)", texto):
        destino = m.group(1).split("#")[0]
        if not destino:
            continue
        candidatos = [(f.parent / destino), (root / destino.lstrip("./"))]
        if not any(c.exists() for c in candidatos):
            fallos.append(f"{f.relative_to(root)}: enlace roto -> {destino}")

if fallos:
    print("validar-forma: hallazgos", file=sys.stderr)
    for x in fallos:
        print("  - " + x, file=sys.stderr)
    sys.exit(1)
print("validar-forma: sin hallazgos")
PY
