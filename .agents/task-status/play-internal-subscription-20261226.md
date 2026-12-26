# Play internal publishing + subscription testing — 2026-12-26

- Task: Resume run 76 ("publish those to play internal so i can test it? i want the subscription testing work on them as well") after the Antigravity quota was exhausted.
- Scope: publish the redesigned mobile / TV / Wear OS builds to the Google Play **internal** test track and make Play Billing subscription testing work (Play Console products, license testers, test track).
- Owner: T3 Code / hy4 (Antigravity CLI unavailable: quota exhausted).
- Baseline: branch `feature/android-xr`, HEAD `4f5fd0b`; other staged/unstaged work present and preserved.

## Findings
- Play Console (Chrome, `rodrigmatrix@gmail.com`, developer `5346711690432954285`, app `4974084019851327432`) internal release: `dev-mobile-520077-tv-520075` (versionCodes `520075`, `520077`, completed). Production: `dev-mobile-520074-tv-520075` (`520062`, `520074`, `520075`). Highest uploaded code: `520077`.
- GitHub workflow `google-play-internal.yml` last upload attempt (2026-10-18, `520070`) failed: "Play automatic protection requires a minimum SDK version of 24 or higher. The uploaded App Bundle has a minimum SDK version of 23." App shows "Default protection" in Console. Prior task `play-internal-protection-20261018.md` decided to keep minSdk 23 and disable protection per release.
- GH environment `google-play-internal` has all 10 secrets (incl. `WEATHER_YOU_UPLOAD_KEYSTORE_BASE64`) and 2 variables. CI is authenticated; local `keystore.properties`, `keystore/release`, `google-services.json` and `compose-charts-android-1.0.aar` are present.
- `t3u-64aa5b12-google-play` MCP tools work (list_releases), no bundle-upload tool. gcloud user token lacks `androidpublisher` scope, no ADC; direct local Play API upload not available.
- Play Console nav: Monetize with Play → Products → "Subscriptions" is greyed/disabled. Notification: "urgent issue with your payments account that requires your attention". Monetization setup / license testing to be checked.
- Local `googlePlayRelease` merged manifest already contains `com.android.vending.BILLING` (Play Billing 8.1.0).
- Product IDs in code: `weatheryou_plus` (base plans `monthly`, `yearly`; offer `free-trial-7d`), `weatheryou_plus_lifetime`, legacy `donation_supporter/friend/patron`.
- `:wearos` has hardcoded `versionCode 1`; needs env-driven version code for Play upload.

## Stage / next action
Stage: builds + Play internal publish complete; Play Console product setup partially done
(`weatheryou_plus` container created), `Review — validation blocked` on real Play Billing purchases.
Next: fix the payments-account issue, then add `monthly`/`yearly` base plans + `free-trial-7d`
offer, create `weatheryou_plus_lifetime`, add license testers/testers, create the Firebase A/B
experiment, and verify the purchase funnel on a Play-installed build.
Commit `eed631b` records the publish milestone (local only; no remote push requested).

## Results / artifacts
- Built `:app:bundleGooglePlayRelease` with `VERSION_CODE=520120` — BUILD SUCCESSFUL in 11m49s; merged manifest `android:versionCode="520120"`, `com.android.vending.BILLING` present; jarsigner verified (upload cert valid to 2221-12-17).
- `:tv:bundleRelease` / `:wearos:bundleRelease` initially FAILED on `validateSigningRelease`: keystore path in `keystore.properties` is module-relative and only `app/keystore/release` existed. Copied the existing upload keystore to `tv/keystore/release` and `wearos/keystore/release`; added those paths to `.gitignore`; restarted both builds with `VERSION_CODE=520121` / `520122`.
- Helpers under `H:\Development\Android\artifacts\weather-you\play-internal-subscription-20261226\`: `play-api.mjs`, `publish-internal.mjs`, `check-edit.mjs`, `create-subscription.mjs`, `regions.mjs`, `catalog.mjs`, `testers.mjs`.
- Play API service account `weather-you-play@weatheryou-cfaf5.iam.gserviceaccount.com` can create edits / read tracks / upload bundles: dry-run uploaded the 520120 AAB to a throwaway edit (`versionCode 520120`) and deleted the edit. So the 2026-10-18 automatic-protection/minSdk-23 upload error is NOT currently blocking.
- Catalog read: subscriptions = `monthly_subscription` only; one-time products = `donation_supporter`, `donation_friend`, `donation_patron`, `remove_ads_product` (inactive), `small_donation` (inactive). `weatheryou_plus` and `weatheryou_plus_lifetime` DO NOT exist yet.
- `edits.testers` for internal/alpha/beta is empty (`{}`).
- PUBLISHED: one edit `12730543941779921709` validated and committed.
  `internal` → `m3e-internal-20261226` (`520120` mobile, `520121` TV, completed);
  `wear:internal` → `m3e-wear-internal-20261226` (`520122`, completed).
  `edits.tracks.list` and the `google-play` MCP `list_releases` confirm both releases.
- QA report: `H:\Development\Android\artifacts\weather-you\play-internal-subscription-20261226\qa-report.md`.
  No emulator started; `adb devices` empty, so no task-owned cleanup needed.

## Play Console UI pass (DeskDive restarted after operator pauses)
- Created subscription container `weatheryou_plus` / "WeatherYou Plus" (confirmed via API).
- Base plan `monthly` (auto-renewing, Monthly) could not be saved: "Your changes couldn't be saved".
  No field-level error; payments-account notification is the likely cause. `weatheryou_plus_lifetime`
  draft was discarded cleanly (nothing created).
- DeskDive gates text containing spaces behind a local Confirm overlay; reviews expired unanswered
  and the operator paused repeatedly, so finished form entry needs either local Confirm approvals
  or an admin OAuth credential for the Monetization API.
- `monetization.subscriptions.patch` with the release-only SA also returns 403.

## Blockers
- Service account has release-only Play Console permissions: `monetization.subscriptions.create` (400 "Regions Version must be specified" then 403 with `regionsVersion.version=2022/02`), `monetization.convertRegionPrices` 403, legacy `inappproducts.list` 403 "Please migrate to the new publishing API". Product creation requires Play Console UI or an admin OAuth credential.
- DeskDive (local Chrome computer-use, Play Console logged in as `rodrigmatrix@gmail.com`) was paused by the operator after an omnibox navigation triggered a local Confirm review; `session_resume` refuses while paused.
- License testing accounts, internal tester list, product prices, and Firebase A/B experiment creation are Console-only actions; Play Console shows an "urgent issue with your payments account" notification that may block product pricing.
