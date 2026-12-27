# Agent guidance

Rules for any coding agent working in this repo.

## Open tasks

Concrete work an agent can pick up. Re-check the default branch, open pull requests, and these sources before starting, because another agent may already be on the item.

- Install the CI debug APK on a real device and run the MANUAL end to end, on Android 13 and 14+ if possible (from `ROADMAP.md`)
- Confirm Stop leaves no test provider behind (the real location returns in Maps). (from `ROADMAP.md`)
- Release signing from the `VG_RELEASE_*` CI secrets, then a first GitHub Release (which pings fleet-fdroid). (from `ROADMAP.md`)

## Fleet rules for coding agents

- Attribute every file, commit, pull request, issue, and release note to Victorious <Victorious93@users.noreply.github.com>. Do not put a personal name in any repository file or public artifact.
- Use the dark neon theme: background `#0B0F1A`, cyan `#00E5FF`, magenta `#FF2BD6`. Do not use white backgrounds. Keep user-facing text in English.
- Work on a branch and open a pull request. Squash-merge only when every CI check is green and the pull request is mergeable, not a draft, and has no conflicts. If the repository has no CI checks, a docs-only pull request may merge.
- Whenever a feature is added, new code is added, or a pull request is merged, update this repo's README to mirror the change, and record the change for the Fleet Guide handbook.
- Keep fleet apps standalone. Cross-app integration stays optional.
- Never commit secrets.

## Report-back format

- What changed
- Files touched
- Pull request link
- CI result actually observed
- Merged, or still open and why
- What was tested, and what was not tested
- Claims labeled [Certain], [Likely], or [Guessing]
