#!/usr/bin/env bash
set -euo pipefail

# Inputs (env): PR, SHA, RESULT, RUN_URL, GH_TOKEN, GITHUB_REPOSITORY
marker="<!-- ticket-report -->"

comment="$(gh api "repos/$GITHUB_REPOSITORY/issues/$PR/comments?per_page=100" \
    --jq "[.[] | select(.body | startswith(\"$marker\"))] | first // empty")"
if [[ -z "$comment" ]]; then
    exit 0
fi

id="$(jq -r .id <<< "$comment")"
body="$(jq -r .body <<< "$comment")"
case "$RESULT" in
    success) icon="✅ green" ;;
    failure) icon="❌ red" ;;
    *) icon="⚪ $RESULT" ;;
esac
runs="$(grep -c '^| \[#' <<< "$body" || true)"
row="| [#$((runs + 1))]($RUN_URL) | \`${SHA:0:7}\` | $icon |"

gh api -X PATCH "repos/$GITHUB_REPOSITORY/issues/comments/$id" -f body="$body
$row" --jq .html_url
