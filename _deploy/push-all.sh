#!/usr/bin/env bash
#
# push-all.sh — crea (si no existen) y sube los 53 repos por módulo del Patterns-Lab a GitHub.
# Cada módulo de patterns-lab/<categoria>/<modulo> se publica como repo PÚBLICO: patterns-lab-<modulo>
#
# Autenticación — dos modos (autodetecta):
#   A) gh CLI:   gh auth login    (recomendado)   -> el script usa `gh repo create ... --push`
#   B) Token:    export GITHUB_TOKEN=ghp_xxx  y   export GH_USER=tu_usuario_github
#                -> crea el repo por API y pushea por https con el token
#
# Uso:
#   cd patterns-lab
#   bash _deploy/push-all.sh            # crea y sube todos
#   bash _deploy/push-all.sh --dry-run  # muestra qué haría, sin tocar GitHub
#
# Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com
set -euo pipefail

DRY=0; [ "${1:-}" = "--dry-run" ] && DRY=1
LAB_ROOT="$(cd "$(dirname "$0")/.." && pwd)"
GITIGNORE="$LAB_ROOT/_deploy/.gitignore.template"
STAMP="Maximiliano Rodrigo Soria <maximilianorodrigosoria@gmail.com>"
STAGE="$(mktemp -d)"; trap 'rm -rf "$STAGE"' EXIT

have_gh=0
if command -v gh >/dev/null 2>&1 && gh auth status >/dev/null 2>&1; then have_gh=1; fi
if [ "$DRY" -eq 0 ]; then
  if [ "$have_gh" -eq 0 ] && [ -z "${GITHUB_TOKEN:-}" ]; then
    echo "ERROR: no hay 'gh' autenticado ni GITHUB_TOKEN. Configurá uno (ver cabecera del script)." >&2
    exit 1
  fi
  if [ "$have_gh" -eq 0 ]; then : "${GH_USER:?Definí GH_USER=tu_usuario_github cuando usás GITHUB_TOKEN}"; fi
fi

create_and_push() { # $1=repo_name  $2=src_dir  $3=descripcion
  local repo="$1" src="$2" desc="$3"
  echo "==> $repo"
  if [ "$DRY" -eq 1 ]; then echo "   (dry-run) crearía y subiría desde $src"; return; fi
  local work="$STAGE/$repo"; mkdir -p "$work"
  # copiar el módulo limpio (sin build/.git)
  rsync -a --exclude '.git' --exclude 'build' --exclude '.gradle' "$src"/ "$work"/
  cp "$GITIGNORE" "$work/.gitignore"
  ( cd "$work"
    git init -q -b main
    git add -A
    git -c user.name="Maximiliano Rodrigo Soria" -c user.email="maximilianorodrigosoria@gmail.com" \
        commit -q -m "feat: $repo — módulo del Patterns-Lab ($desc)"
    if [ "$have_gh" -eq 1 ]; then
      gh repo create "$repo" --public --source=. --remote=origin \
         --description "$desc · Patterns-Lab · Maximiliano Rodrigo Soria" --push
    else
      curl -fsS -H "Authorization: token $GITHUB_TOKEN" https://api.github.com/user/repos \
        -d "{\"name\":\"$repo\",\"private\":false,\"description\":\"$desc · Patterns-Lab\"}" >/dev/null || true
      git remote add origin "https://$GH_USER:$GITHUB_TOKEN@github.com/$GH_USER/$repo.git"
      git push -u origin main
    fi
  )
  echo "   OK -> $repo"
}

while IFS=$'\t' read -r moddir repo cat; do
  [ -n "$moddir" ] || continue
  create_and_push "$repo" "$LAB_ROOT/$moddir" "$cat"
done < "$LAB_ROOT/_deploy/repos.tsv"

echo "Listo. $(wc -l < "$LAB_ROOT/_deploy/repos.tsv") repos procesados."
