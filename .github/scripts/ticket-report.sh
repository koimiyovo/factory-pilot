#!/usr/bin/env bash
set -euo pipefail

# Inputs (env): ISSUE, EXEC_FILE, STARTED_AT (ISO 8601), GH_TOKEN, GITHUB_REPOSITORY
marker="<!-- ticket-report -->"
now="$(date -u +%Y-%m-%dT%H:%M:%SZ)"

seconds_between() {
    echo $(( $(date -u -d "$2" +%s) - $(date -u -d "$1" +%s) ))
}

human_duration() {
    local s="$1"
    printf '%dm%02ds' $((s / 60)) $((s % 60))
}

duration_ms=0; turns="?"; cost="?"; tokens_in="?"; tokens_out="?"
if [[ -n "${EXEC_FILE:-}" && -f "$EXEC_FILE" ]]; then
    result="$(jq -c '[.[] | select(.type == "result")] | last // {}' "$EXEC_FILE")"
    duration_ms="$(jq -r '.duration_ms // 0' <<< "$result")"
    turns="$(jq -r '.num_turns // "?"' <<< "$result")"
    cost="$(jq -r 'if .total_cost_usd then (.total_cost_usd * 100 | round / 100 | tostring) else "?" end' <<< "$result")"
    tokens_in="$(jq -r '(.usage.input_tokens // 0) + (.usage.cache_read_input_tokens // 0) + (.usage.cache_creation_input_tokens // 0)' <<< "$result")"
    tokens_out="$(jq -r '.usage.output_tokens // "?"' <<< "$result")"
fi

pr="$(gh pr list --state open --limit 50 --json number,body \
    --jq "[.[] | select(.body | test(\"(?i)(closes|fixes|resolves) #${ISSUE}\\\\b\"))] | first | .number // empty")"

if [[ -n "$pr" ]]; then
    pr_json="$(gh pr view "$pr" --json additions,deletions,changedFiles,createdAt)"
    additions="$(jq -r .additions <<< "$pr_json")"
    deletions="$(jq -r .deletions <<< "$pr_json")"
    files="$(jq -r .changedFiles <<< "$pr_json")"
    created="$(jq -r .createdAt <<< "$pr_json")"
    tests_by_file="$(gh pr diff "$pr" | awk '/^\+\+\+ b\//{f=substr($0,7)} /^\+[[:space:]]*@Test/{c[f]++} END{for(k in c) printf "| `%s` | %d |\n", k, c[k]}' | sort)"
    tests="$(awk -F'|' '{s+=$3} END{print s+0}' <<< "$tests_by_file")"
    lead="$(human_duration "$(seconds_between "$STARTED_AT" "$created")")"
    size_flag=""
    if (( additions + deletions > 400 )); then
        size_flag=" ⚠️ large: consider smaller tickets"
    fi
    target="$pr"
    outcome="Pull request #$pr opened"
else
    additions="-"; deletions="-"; files="-"; tests="-"; tests_by_file=""; size_flag=""
    lead="$(human_duration "$(seconds_between "$STARTED_AT" "$now")") (no PR)"
    target="$ISSUE"
    outcome="No pull request: the agent stopped (see the issue comments, needs-info?)"
fi

body="$marker
## Ticket report: #$ISSUE

$outcome

| Metric | Value |
|---|---|
| Lead time (label to PR) | $lead |
| Agent duration | $(human_duration $((duration_ms / 1000))) |
| Agent turns | $turns |
| Estimated cost (API equivalent) | \$$cost |
| Tokens in / out | $tokens_in / $tokens_out |
| PR size | +$additions / -$deletions in $files files$size_flag |
| Tests added | $tests |

$(if [[ -n "$tests_by_file" ]]; then printf '### Tests added by file\n| File | Tests |\n|---|---|\n%s\n\nThe tests of each acceptance criterion are listed in the pull request description.\n' "$tests_by_file"; fi)

### CI runs on this PR
| Run | Commit | Result |
|---|---|---|"

gh api "repos/$GITHUB_REPOSITORY/issues/$target/comments" -f body="$body" --jq .html_url
