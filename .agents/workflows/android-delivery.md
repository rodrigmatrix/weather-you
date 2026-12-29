# Android App Delivery Workflow — repository execution

This runbook applies to implementation requests in this repository. The main thread coordinates the work and owns acceptance; workers and reviewers are Claude Opus 5.6 agents. This is a procedure to execute during a task, not a background scheduler. The shared pickup board is in the Workflow chat; record task checkpoints in `.agents/task-status/<task-id>.md` so another chat can resume from evidence.

## Start and preflight

1. Read repository `AGENTS.md`, inspect the current Git status, and preserve other active work. Give the request a task ID. Record scope, affected modules/form factors, current stage, and next action in its checkpoint. Check that Git actually succeeded.
2. Dot-source `.agents/scripts/android-environment.ps1` in every new PowerShell command session that runs Java, Gradle, ADB or emulators. Environment changes in a previous command are not inherited by later commands. The script sets the process environment and exposes `$AndroidDelivery` with absolute tool paths and the actual Gradle root. For WeatherYou the Gradle root is the nested `weather-you` directory. For Material Player it is the repository root.
3. Run Java and wrapper version checks from that Gradle root. Use JDK 21 on H:, not Android Studio's bundled Java 25 with the existing Gradle 8.x wrappers. Use `gradlew.bat` on Windows. Prefer `.agents/scripts/invoke-android-gradle.ps1 -GradleArguments @('--version')` (or the required build tasks); it sets the process environment, runs from the real Gradle root, and fails on a nonzero native exit. For Java/ADB/emulator commands, inspect `$LASTEXITCODE` immediately after invocation. Inspect error output too; do not mask a failed command with a succeeding command afterward.
4. List AVDs using the H: emulator path with `ANDROID_AVD_HOME` set. The five profiles are Phone, Tablet, Foldable, AndroidTV, and WearOS. Missing PATH entries or an empty C: AVD list do not prove a tool/profile is unavailable.

## Team setup

Use this when a request has two or more independent tasks. A single small fix stays in one thread.

**Main thread** (the one the user talks to, working in the main checkout): plans, delegates, integrates, changes version codes and publishes.

**Workers**: up to 3, each started with T3 `delegate_task`, `target.model` `claude-opus-5-6`, `target.options` `{"effort": "medium"}`, `isolation: "worktree"`. Default split:

| Worker | Owns | Emulators |
|---|---|---|
| Phone | `weather-you/app` and phone feature modules | Phone, plus Tablet and Foldable for layout changes |
| TV | `weather-you/tv` | AndroidTV |
| Watch | `weather-you/wearos` | WearOS |

The split can follow the tasks instead, as long as two workers never edit the same files. Shared code (`common`, `domain`, `data`, string resources) has one owner at a time, named in each brief.

**Before delegating**: worktrees start from the main thread's current commit, and uncommitted edits do not reach them. Commit the work they need first. Pushing is not required. If another thread is in the middle of a task in the main checkout, do not commit its work; wait or ask the user.

**Each brief** states the goal, what done means, the files the worker owns, and that its first step is `.\.agents\scripts\setup-worktree.ps1`, which copies the local build settings that git does not carry.

**Each worker** builds, tests on its own emulator, saves screenshots, commits on its own branch and reports the commit hash. Workers never push, merge, change version codes or publish.

**Review**: a fresh Claude Opus 5.6 agent at medium effort that did not write the change reviews each one. Fix its findings before integrating.

**Integration**: the main thread brings in one worker commit at a time, builds every affected app once with everything combined, then does the store step below. Remove a finished worktree only after its commit is integrated.

**Reports to the user**: what is done, what is blocked, and what needs a decision.

## UX design and implementation handoff

For new or substantially changed user-visible flows, layouts, themes, components or motion, write a design brief before implementation, either directly or through a delegated design agent. Small UI fixes may use a focused design review; backend-only work does not need one. State the affected screens, user goal, device targets, constraints and expected deliverable.

The designer provides a Material 3 Expressive brief with screen/state layouts, reusable tokens/components, motion, accessibility and per-device acceptance criteria. It also understands Apple Liquid Glass and can compare or specify that direction when requested, identifying native Apple behavior versus custom Android treatments and their fallbacks. Consult current official Material and Apple guidance. Codex reconciles the brief with Android Architect for feasibility and hands it to Android Engineer for implementation under the existing below-40% usage routing rule.

After implementation, the reviewer checks actual screenshots and layouts against the brief and exercises the affected flows, adaptive states, navigation, accessibility and performance. Resolve material deviations or report the blocker before Done. Save the brief, review findings and QA evidence with the task artifacts and show useful previews in the owning chat.

## Completion checks for implementation

### Firebase configuration in CI

For workflows that need Android Firebase configuration, install a pinned Firebase CLI and fetch it with `firebase apps:sdkconfig android <FIREBASE_ANDROID_APP_ID> --project <FIREBASE_PROJECT_ID>`. Authenticate the CLI through the workflow's short-lived Google OIDC credentials (`GOOGLE_APPLICATION_CREDENTIALS`); do not keep a base64 `google-services.json` secret or a long-lived `FIREBASE_TOKEN`. Use a dedicated, least-privilege Firebase reader service account and validate the downloaded project ID and Android package name before building. Store app/project identifiers as CI variables, materialize the JSON only for the build, and delete it in an `always()` cleanup step. Keep Firebase read access separate from Play publishing permissions.

1. **Code and architecture review:** Review the final diff against the request and existing module patterns. Check Android dependency, lifecycle and flavor decisions. Record findings and resolve material issues before completion.
2. **Build:** Compile each affected app/variant and relevant modules with the existing wrapper. For WeatherYou, mobile Google Play and F-Droid are separate variants; TV and Wear OS are separate apps. Wait for a terminal build result. Do not mark a task Done after merely launching Gradle or changing source. Run focused tests/checks appropriate to the change and record the result; avoid unrelated broad suites.
3. **Install and device QA:** Build success must precede APK installation. Before starting an emulator, inspect current ADB devices and listening ports. Choose an unused even console port (for example 5560 or 5562), pass `-port <port>` when launching, and record the owned emulator PID, AVD name, and `emulator-<port>` serial in the task checkpoint. Use `adb -s <serial>` for install, launch, checks, screenshots, and shutdown; recheck the AVD name before targeting it. Reuse another task's emulator only by coordinated agreement and never stop it. Install the matching APK, launch it, confirm the process/activity is usable, and exercise the changed flow. Save useful screenshots and filtered logs under the H: task artifacts folder. Cover every affected form factor: phone/tablet/foldable for adaptive mobile UI, Android TV for TV/shared changes, and Wear OS plus phone pairing for entitlement/sync changes. Boot completed alone is infrastructure evidence, not app QA. Use at most three concurrent emulators, one per worker, and stop only instances owned by this task. Inside T3 Code, use its device tools to interact with the screen.
4. **Billing limitations:** Real product price, purchase/restore, acknowledgement, and phone/watch purchase sync checks need configured Play products and the appropriate Play test distribution/account. Describe emulator UI checks separately from real purchase verification. Record missing Play prerequisites without claiming that billing passed.
5. **Report and checkpoint:** Provide the changed files, architecture review outcome, command exit results, per-device QA evidence, and outstanding prerequisites. Mark Done only when the required checks pass. If source work is complete but build/device checks are blocked, record `Review — validation blocked` with the exact blocker and next action. Continue independent checks that remain possible.

## Git commits at milestones

The user authorizes local Git commits for completed changes/features and meaningful development milestones. Make those commits as part of the task without asking for confirmation again. The main thread owns integration; workers commit only inside their own worktree. This avoids concurrent edits to a shared Git index.

Commit when a feature/fix has passed its required checks, or when a coherent milestone is complete: a reviewed architecture step, an independently useful build/tooling repair, a tested implementation stage, QA-driven corrections, or a finished workflow/documentation update. Keep one clear purpose per commit. If external prerequisites block final acceptance but the completed milestone is useful to preserve, make a clearly labelled checkpoint commit and describe exactly which checks remain blocked. A checkpoint commit does not mean the task or feature is Done.

Before each commit:

1. Recheck Git status and the staged-path list against the task's baseline. Identify task-owned files/hunks; preserve existing staged and unstaged work from the user or other chats.
2. Stage only explicit task-owned paths/hunks. When unrelated work is already staged, use a scoped commit (such as `git commit --only -- <explicit-paths>` for fully task-owned files), or a separate worktree/index strategy that preserves that work. For a mixed-ownership file, isolate the owned hunks; do not commit the whole file by assumption. If ownership cannot be established, record the overlap and continue independent work until it can be resolved.
3. Review the selected patch and run `git diff --cached --check -- <explicit-paths>`. Ensure the selected files contain no credentials, private configuration, signing material, accidental generated outputs, or unrelated changes. Keep screenshots/logs/APKs in the H: evidence directory unless the task specifically calls for a sanitized repository fixture.
4. Record the actual validation performed. Use the repository's existing commit convention where present; otherwise use descriptive `feat:`, `fix:`, `refactor:`, `docs:`, or `chore:` subjects. A checkpoint subject/body must identify the milestone and remaining checks. Use the configured Git identity; never invent an author or hide a commit failure.

Create the local commit, verify its resulting hash and changed-path list, and confirm unrelated staged work remains intact. Save the hash in the task checkpoint/QA report. The user-facing completion reply must include each new commit's short hash, purpose, and validation status alongside the QA evidence and emulator cleanup result. A failed commit remains pending with its concrete error; do not report it as saved. Remote pushes, publishing, history rewrites, and unrelated repository changes follow the user's explicit task authorization.


## Light and dark mode UI QA

Every UI QA pass must exercise the affected screens and flows in both light and dark mode on each affected device target (phone, tablet, foldable, TV and Wear OS where supported). Dark mode is a required acceptance check, not an optional screenshot. Backend-only changes with no affected UI can record this check as not applicable with a reason.

Record the app's theme preference (system/light/dark, where available), device theme and effective rendered mode. Use the app's own controls when present and the device/system setting for follow-system behavior. Verify that changing a setting actually changes the rendered app; a system toggle alone is not evidence of dark mode. Exercise switching light to dark and back, including follow-system behavior when supported, and check that the selected preference survives relaunch. Preserve/restore the original settings on shared devices and coordinate changes with their owner.

In each mode inspect affected normal/loading/empty/error/disabled/selected states, text and icon contrast, semantic colors, surfaces/cards/dialogs, navigation and system bars, artwork/image overlays, translucent/glass surfaces and TV focus indicators. Check for hardcoded colors, invisible controls, unreadable text and flashes or stale theme state after switching. Cover adaptive layouts and text scaling where relevant. Compare both modes against the brief and exercise the actual flows. Screenshots alone do not prove interaction checks or measured contrast passed.

Capture matching light/dark screenshots for representative affected screens and failures before emulator cleanup; include device, screen/state and mode in file names/captions. Record separate per-device/per-mode Pass, Fail, Blocked or Not run results and actual commands/actions in the QA report and owning chat. If a target intentionally has a fixed theme, inspect that rendered UI, explain the design constraint and mark the unavailable mode not applicable rather than passed. Missing/blocked required dark-mode checks keep UI acceptance incomplete; do not claim full QA completion.

## QA evidence in the final reply

After each QA pass, reply in the owning task chat with evidence the user can inspect. Do this for passing, failing, and partially blocked runs. Saving files or receiving a subagent response alone does not satisfy the reporting step: the main thread must present the results and evidence to the user.

Save a task-specific `qa-report.md` under `H:\Development\Android\artifacts\<repository>\<task-id>\`, using `.agents/templates/qa-report.md` as a starting point. Identify the tested build/variant and source revision (including whether local edits were present), test date, device/AVD and Android API, and the actual checks performed. For each case, record expected behavior, observed behavior, and Pass, Fail, Blocked, or Not run. Distinguish automated checks, manual emulator checks, and external prerequisites such as real Play purchase verification.

Collect screenshots of the affected UI flows and failures, relevant filtered/redacted logs, and build/test summaries with commands and exit codes before closing emulators. For foldable/layout checks capture each exercised state; for TV record the remote/focus steps; for phone/watch checks identify the paired devices and synchronization steps. Link actual files for every evidence item. If no screenshot or log was collected, state that gap instead of inventing an artifact or using an old image as current evidence.

The final chat reply must contain:

- A concise result summary and a per-device/check list or compact table showing Pass, Fail, Blocked, and Not run accurately.
- Clickable Markdown links with absolute paths to the QA report, relevant screenshots, and build/test/runtime logs. Show representative screenshots inline when the chat supports local image previews; keep the full evidence matrix in the linked report.
- Reproduction steps for failures, outstanding prerequisites, and emulator cleanup status (closed, intentionally retained with reason, or cleanup failed).

Confirm linked files exist and screenshots depict the claimed check before replying. Include only useful, sanitized evidence; never disclose credentials, private configuration, purchase tokens, or personal account details in logs/screenshots. An agent's review text is review evidence, not proof that app runtime testing passed.


## Emulator lifecycle and cleanup

Close task-owned emulators as soon as their device checks finish, whether checks pass or fail. Also clean up before ending, cancelling, or blocking a task when no immediate device check still needs the running instance. Waiting for code review, a new build, Play products, account access, or user input normally does not require an emulator to stay running. Preserve screenshots, filtered logs, and useful reproduction notes before shutdown.

Wrap device-check execution in a `try/finally` cleanup step (or equivalent task cleanup) so a failed install, launch, or assertion still triggers teardown. Keep an instance running only for an immediate follow-up check that needs the same live state, or an explicit user debugging request. Record the retention reason, owner, serial/PID, and next action in the task checkpoint; revisit retention when that action finishes. Checkpoints must say which emulators were stopped and which remain intentionally running.

For each owned instance, verify its recorded serial and AVD identity, then request graceful shutdown with `adb -s <owned-serial> emu kill`. Check the native exit code, poll for that serial to disappear from ADB, and verify the recorded emulator PID has exited. Allow a bounded shutdown wait (up to 30 seconds). If graceful shutdown fails, inspect the owned PID and its command line to confirm it still matches the task's AVD/port before considering termination of that specific process through the permitted execution mechanism. Record a concrete cleanup failure if it cannot be stopped.

Stop only task-owned instances; coordinate any shared/reused instance with its owner. Never kill all emulator processes, use a process-name wildcard, shut down another task's device, delete AVD files, or wipe device data as cleanup. Task completion reporting must include emulator cleanup status.


## Secrets and external actions

Never print or send the contents of `local.properties`, `keystore.properties`, `.env`, signing keys, service-account files, credential stores, or full environment dumps to any agent/tool transcript. Do not run broad searches that include those files. SDK pointers may be maintained by a scoped script that changes only `sdk.dir`, preserves all other lines, and emits no file values. Subagent prompts must carry this rule explicitly. Runtime build processes may use existing credentials locally; do not echo them.

Production Play uploads/rollouts, backend migrations/deployments, and account changes require the user's explicit authorization for the concrete action. Prepare reviewable artifacts first. Maintain the user's existing app decisions, including WeatherYou's current client-only donation choice; a workflow review is not authorization to redesign that feature.

## Mass Fusion Store delivery

Main thread only. After an accepted Weather You feature change, increment the app version code and run `.\.agents\scripts\Build-And-PublishStoreApk.ps1`. This builds the Google Play debug variant and replaces the single Weather You debug APK in the PC bridge with its package metadata, icon and SHA-256. The publisher checks the package ID and APK signature and keeps no APK history. Configure `MASS_FUSION_STORE_PROJECT` or `MASS_FUSION_STORE_DATA` only if the PC paths differ from their defaults.
