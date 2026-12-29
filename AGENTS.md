# Android App Delivery Workflow

After an accepted app feature or fix intended for the Mass Fusion Store, the main thread (never a worker) follows the Store section in `.agents/workflows/android-delivery.md` and publishes the Weather You debug APK before reporting the app change complete. This authorization covers the private PC catalog only, not public release publishing.

For development and code review in this repository, read `.agents/workflows/android-delivery.md` before starting. This is the required local execution procedure for the user's Android workflow.

- Dot-source `.agents/scripts/android-environment.ps1` in each new command session. Use its explicit H: JDK 21/SDK/AVD paths and `$AndroidDelivery.GradleRoot`; WeatherYou's Gradle project is nested inside the repository.
- For implementation requests, complete code/architecture review, affected builds and focused checks, APK installation, and QA on the affected device targets before reporting Done. Record a real blocker and incomplete checks when validation cannot finish. Continue independent checks that remain possible.
- Team setup for larger work: one main thread coordinates up to 3 Claude Opus 5.6 workers, each in its own worktree, and a fresh Claude Opus 5.6 reviewer checks every change. The main thread, workers and reviewers all run at medium effort unless the user asks otherwise. See "Team setup" in the runbook. A single small fix needs no workers.
- Workers run `.\.agents\scripts\setup-worktree.ps1` first. They commit on their own branch and never push, merge, change version codes or publish.
- Preserve other active work. Keep a resumable checkpoint at `.agents/task-status/<task-id>.md` with stage, command/session identifiers, results, artifact paths, blockers, and next action. A Markdown task board does not schedule itself or resume an idle chat automatically.
- Never print or transmit private configuration, credential files, signing keys, or full environment dumps. Carry that restriction into every delegated prompt. Keep production publishing/deployment actions subject to the user's explicit authorization.
- Emulator cleanup: close task-owned instances immediately after their device checks finish, and on task completion/failure/cancellation or a wait that needs no running device. Preserve evidence, use graceful shutdown, verify serial/PID exit, and record cleanup status. Retain only for an immediate follow-up check or explicit debugging request; record the reason and coordinate shared instances with their owner.

- QA evidence reply: after every QA pass, publish the actual per-device/check results in the owning chat with clickable absolute-path links to qa-report.md, relevant screenshots and sanitized build/test/runtime logs; show representative screenshot previews where supported. Include failed/blocked/not-run checks, reproduction steps, remaining prerequisites, and emulator cleanup status. Collect evidence before shutdown and verify linked artifacts exist.

- Git milestone commits: the user authorizes local commits after completed features/fixes and coherent important checkpoints. Each agent commits only task-owned files/hunks after the required review/checks, preserving unrelated staged/unstaged work. Label partial checkpoints and outstanding checks honestly. Record the commit hash and validation status in the checkpoint, QA report, and final reply; workers commit only inside their own worktree.

- UX design: write a design brief for new/substantially changed UI flows, layouts, themes and motion; settle the brief before implementation, then have the reviewer check it against real UI evidence. The brief covers Material 3 Expressive, Apple Liquid Glass and adaptive/accessibility criteria.

- Dark mode QA: test affected UI in both light and dark mode on every affected device; verify effective rendering, switching and relaunch behavior, contrast/state/focus readability, and report separate per-mode results with matching screenshot evidence. Record unsupported fixed-theme targets explicitly; incomplete required coverage prevents UI QA completion.
