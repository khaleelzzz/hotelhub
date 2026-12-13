#!/usr/bin/env bash
# Pushes HotelHub to GitHub as pull requests, one per feature branch, merged in order, then tags v1.0.
# Needs: git, GitHub CLI (gh) logged in with `gh auth login`, and an EMPTY repo khaleelzzz/hotelhub.
set -euo pipefail
REPO=${1:-khaleelzzz/hotelhub}

git remote remove origin 2>/dev/null || true
git remote add origin "https://github.com/$REPO.git"
git push -u origin main

BRANCHES=(feature/domain-model feature/persistence-audit feature/payment-adapters
          feature/services-notifications feature/monthly-report feature/command-undo
          feature/console-ui feature/tests docs/design-document)

for b in "${BRANCHES[@]}"; do
  git push -u origin "$b"
  gh pr create --repo "$REPO" --base main --head "$b" --title "$b" \
     --body "$(git log --format='- %s' main.."$b" | tac)"
  # A teammate should review before merging (gh pr review --approve). Merge when ready:
  gh pr merge --repo "$REPO" "$b" --merge --delete-branch=false
  git fetch -q origin && git checkout -q main && git merge -q --ff-only origin/main
done

git tag -a v1.0 -m "HotelHub v1.0 - before the change request"
git push origin v1.0
echo "Done: https://github.com/$REPO"
