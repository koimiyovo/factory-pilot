#!/usr/bin/env bash
set -euo pipefail

if [[ "$BRANCH" == dependabot/* ]]; then
    echo "Dependabot branch: its commit messages cannot carry the branch name, so the prefix check is skipped."
    exit 0
fi

prefix="[$BRANCH] "
failed=0
page=1

while :; do
    subjects="$(gh api "repos/$GITHUB_REPOSITORY/pulls/$PR/commits?per_page=100&page=$page" --jq '.[] | "\(.sha[0:8]) \(.commit.message | split("\n")[0])"')"
    [[ -z "$subjects" ]] && break
    while IFS= read -r line; do
        sha="${line%% *}"
        subject="${line#* }"
        if [[ "$subject" == "Merge "* || "$subject" == "Revert "* || "$subject" == "fixup! "* || "$subject" == "squash! "* ]]; then
            continue
        fi
        if [[ "$subject" != "$prefix"?* ]]; then
            echo "::error::Commit $sha does not start with \"$prefix\": $subject"
            failed=1
        fi
    done <<< "$subjects"
    page=$((page + 1))
done

if [[ "$failed" -ne 0 ]]; then
    echo "Reword these commits (git rebase -i, then reword) so each message starts with \"$prefix\"."
    exit 1
fi
echo "Every commit starts with \"$prefix\"."
