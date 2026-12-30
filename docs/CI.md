# CI and tag releases

SDK source builds, the standalone showcase and the Maven-only integration consumer
compile against Android API 37.1 (minor API level 1), which the current Compose
BOM requires. CI installs `platforms;android-37.1`; install it locally as well.
The consumer uses the same Kotlin/Compose toolchain to verify the candidate AARs.
The minimum and target Android SDK levels are unchanged.

The SDK release workflow publishes all five modules automatically when you push a
stable `vX.Y.Z` tag whose commit is reachable from `main`. For example, `v1.0.1`
produces Maven version `1.0.1` and the runtime constant `1.0.1`. The standalone
showcase adopts `versionName = "1.0.1"` when the version PR merges.

## Version names and Android version codes

Maven libraries have a version string and do not need Android `versionCode`.
The showcase APK needs both. Its code is derived deterministically:

```text
versionCode = major * 1,000,000 + minor * 1,000 + patch
v1.0.0 -> 1000000
v1.0.1 -> 1000001
v1.1.0 -> 1001000
v2.0.0 -> 2000000
```

This increases for each newer stable version and stays the same on a job retry.
Minor and patch components must be 0–999, major 0–2099; `0.0.0`, leading zeros,
prerelease/build suffixes and malformed tags are rejected. These limits keep the
code positive and below Android's maximum. If an already-distributed APK used a
larger code, review the numbering scheme before releasing an update to it.

The tag supplies `-PsdkVersion=X.Y.Z` to release builds. Keep the developer default
in `gradle.properties` on a published version. The showcase pins its own dependency
in `showcase/gradle/libs.versions.toml`. Merge the post-publication PR to advance
both versions and the installation examples together.

## Configure GitHub secrets once

In [repository Settings → Environments](https://github.com/Orthoepiccrown0/webrtc-android/settings/environments),
create an environment named **`maven-central`**. Add these environment secrets:

| Secret                   | Value                                                                                |
| ------------------------ | ------------------------------------------------------------------------------------ |
| `MAVEN_CENTRAL_USERNAME` | Username from your Central Portal user token.                                        |
| `MAVEN_CENTRAL_PASSWORD` | Password from that same token, not your account login password.                      |
| `SIGNING_KEY`            | Entire ASCII-armored private GPG key, including BEGIN/END lines and actual newlines. |
| `SIGNING_PASSWORD`       | Private key passphrase. Leave unset if the key is unprotected.                       |

Use the same signing identity whose public key is on Ubuntu's keyserver. The
public key, its ID, Firebase client configuration and APK signing keystore do not
replace the private GPG key. No `SIGNING_KEY_ID` secret is needed: the exported key
selects the signing identity. GitHub's multiline secret uses actual newlines;
Java-properties-style literal `\n` escapes are not needed here.

For an automatic release, leave required environment reviewers disabled. You can
choose required reviewers if you want approval before the publish job instead.
Restrict environment deployment branches/tags to tags matching `v*`, and use a
repository tag ruleset to restrict creation/update/deletion of release tags to
release maintainers. The workflow separately enforces the exact tag syntax and
`main` ancestry. Never supply release secrets to pull-request jobs.

If you already use the [GitHub CLI](https://cli.github.com/manual/gh_secret_set),
after creating the environment you can configure secrets without putting values
in command arguments or repository files:

```sh
gpg --armor --export-secret-keys C89C78F7EA64BA09 | \
  gh secret set SIGNING_KEY --env maven-central --repo Orthoepiccrown0/webrtc-android
gh secret set SIGNING_PASSWORD --env maven-central --repo Orthoepiccrown0/webrtc-android
gh secret set MAVEN_CENTRAL_USERNAME --env maven-central --repo Orthoepiccrown0/webrtc-android
gh secret set MAVEN_CENTRAL_PASSWORD --env maven-central --repo Orthoepiccrown0/webrtc-android
```

The last three commands prompt for their secret values. Omit `SIGNING_PASSWORD`
for an unprotected key. The key-export command pipes the private block directly
to GitHub CLI; do not run it without the pipe or paste its output into chat/logs.
Retain an encrypted offline backup and the public-key revocation certificate.

No showcase Firebase/Worker configuration or application signing key is required.
The CI showcase uses empty host configuration; tests use the isolated fake-provider
runner. CI does not deploy Firebase, the Worker, D1 or any live application.

## Configure repository permissions

The workflow uses the built-in `GITHUB_TOKEN`. In **Settings → Actions → General →
Workflow permissions**, enable [Allow GitHub Actions to create and approve pull
requests](https://docs.github.com/en/repositories/managing-your-repositorys-settings-and-features/enabling-features-for-your-repository/managing-github-actions-settings-for-a-repository).
Repository or organization rules must permit the bot to push `release/directstream-*`
branches. Keep branch protection on `main`. The workflow never approves or merges a PR.

Only `github-release` and `sync-version` request write access to contents. Only
`sync-version` can open PRs. Neither job receives Maven or signing credentials.
GitHub may require a maintainer to [approve workflow runs for a bot-created PR](https://docs.github.com/en/actions/concepts/security/github_token).

## Release a new version

First merge the workflow and the reviewed SDK changes to `main`, and configure
the environment secrets. Choose a stable version higher than all published
versions and stable tags reachable from `main`. Replace `X.Y.Z` before running
these commands from an up-to-date checkout.

```sh
git switch main
git pull --ff-only
git fetch --tags
git tag -a vX.Y.Z -m "DirectStream X.Y.Z"
git push origin refs/tags/vX.Y.Z
```

Pushing the tag starts the workflow from the tagged commit. Both annotated and
lightweight tags work. Push one release tag at a time.

The release workflow:

1. Validates tag syntax, checkout/tag identity and `origin/main` ancestry.
2. Rejects existing coordinates or versions older than published metadata/main
   tags, including after a Git history rewrite.
3. Runs API/boundary/formatting checks, JVM tests, showcase lint and debug/optimized
   release builds, both local Maven-only consumer flavors, metadata/JNI/R8 checks,
   and the isolated SDK emulator suite on API 35.
4. Starts the `maven-central` environment job, builds/signs all five modules, checks
   publication contents/version/signature files, and opts into **automatic Central
   release** with `-PsdkAutomaticRelease=true`.
5. Waits up to 30 minutes for the POM, Gradle module metadata and AAR at each
   of the five public coordinates. It reads the AAR ZIP header to check availability
   without downloading the full binaries. The job summary includes the installation
   coordinate and showcase code.
6. Publishes a [GitHub Release](https://cli.github.com/manual/gh_release_create)
   for that tag with generated notes and the Gradle starter dependency.
7. Opens a PR from `release/directstream-X.Y.Z` against current `main` to update
   `gradle.properties`, `showcase/gradle/libs.versions.toml`, `README.md`,
   `docs/README.md` and `docs/PUBLICATION.md`.
   Review the diff before merging. Close superseded version PRs.

Ordinary pushes to `main`/`codex/**` and pull requests run the verification workflow
without secrets or publication. Actions are pinned to immutable commit hashes.
Signing-job caching and Gradle configuration caching are disabled; only test reports
are uploaded. Release workflows are serialized and do not cancel an active release.

## Recover a release

Use [Re-run jobs](https://docs.github.com/en/actions/how-tos/manage-workflow-runs/re-run-workflows-and-jobs)
on the specific failed job. GitHub reruns its dependents too. Avoid rerunning the
whole workflow after an upload because preflight rejects published versions.

- **Upload failed or timed out.** Inspect the Central Portal deployment first.
  Never move a released tag or overwrite public coordinates. If any module is
  already public, a new upload needs a new version. If the upload succeeded
  despite the failed job, verify all artifacts and finish the notes and PR manually.
- **Availability timed out.** Check the missing filenames and Central status.
  Retry `availability` after propagation. It has no upload step.
- **Release creation failed.** Check repository permissions and any draft for
  this tag. Resolve drafts manually, then retry `github-release`. Existing public
  notes are preserved.
- **PR creation failed.** Check Actions permissions, branch rules and the five
  files on `main`. Retry `sync-version`. It reuses an identical pushed branch,
  refuses to overwrite a divergent one, and leaves existing PRs (including closed
  ones) alone. If the branch diverged, review it and complete the PR manually.
  A newer stable tag or an equal or newer default suppresses the update.

## Historical validation

Before the GitHub Release and version PR jobs were added, local validation
used a `1.0.1` override while the tracked default remained `1.0.0`:
75 JVM tests, nine release-policy tests (including real Git histories), debug and
optimized release showcase/consumer builds, lint, API/boundary checks, metadata,
native/JNI/R8 checks and all 25 candidate signatures passed. Both showcase APKs
reported name `1.0.1` and code `1000001`. No candidate tag or Central upload was created.

These results do not cover the new publication follow-up jobs. Emulator tests do not replace
physical-device audio, background/FCM cold-start or restrictive-network checks in
[VALIDATION.md](VALIDATION.md). Local manual publishing remains available through
[PUBLICATION.md](PUBLICATION.md), with automatic public release disabled by default.

References: [GitHub tag triggers](https://docs.github.com/en/actions/how-tos/write-workflows/choose-when-workflows-run/trigger-a-workflow),
[GitHub environment secrets](https://docs.github.com/en/actions/how-tos/write-workflows/choose-what-workflows-do/use-secrets),
[publishing plugin](https://vanniktech.github.io/gradle-maven-publish-plugin/central/).
