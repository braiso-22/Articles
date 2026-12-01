#!/bin/sh
# Comprobacion barata tras editar. Las pruebas completas son lentas con Gradle,
# asi que solo se ejecutan si SDD_HOOK_TESTS=1. La verja de verdad es la CI.
cd "$CLAUDE_PROJECT_DIR" || exit 2
file_path=$(jq -er '.tool_input.file_path | select(type == "string" and length > 0)' 2>/dev/null) || exit 0

case "$file_path" in
  *.md)
    # Un articulo nuevo en es/ deberia tener su pareja en en/.
    case "$file_path" in
      */content/articles/*/es/*)
        pareja=$(printf '%s' "$file_path" | sed 's#/es/#/en/#')
        [ -f "$pareja" ] || echo "Aviso: falta la version EN de este articulo ($pareja)." >&2
        ;;
    esac
    exit 0 ;;
  *.kt|*.kts) ;;
  *.ts|*.astro|*.js) ;;
  *) exit 0 ;;
esac

[ "${SDD_HOOK_TESTS:-0}" = "1" ] || exit 0

case "$file_path" in
  *.kt|*.kts) output=$(./gradlew -q :server:test 2>&1) && exit 0 ;;
  *)          output=$(pnpm --filter webApp test 2>&1) && exit 0 ;;
esac

printf '%s\n' "$output" | tail -n 20 >&2
exit 2
