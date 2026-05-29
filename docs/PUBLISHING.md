# Publishing & Deployment Guide

End-to-end runbook for cutting a release of `quantum-shield-crypto-starter` to Maven Central and publishing the docs site to GitHub Pages.

Target coordinates: `dev.rukoni:<module>:<version>` — published modules are `core`, `starter`, `adapter-vault`, `adapter-inmemory`. `sample-app` and `benchmarks` are not published.

---

## 1. One-time setup

### 1.1 Sonatype OSSRH namespace

1. Create a Sonatype Jira account: <https://issues.sonatype.org>.
2. Open a "New Project" ticket requesting the namespace `dev.rukoni`.
3. Prove ownership of `emma.dev` (TXT DNS record) — or use a GitHub-based namespace like `io.github.emma-labs` if you don't own the domain.
4. Wait for approval (usually <2 business days).

### 1.2 GPG signing key

```bash
gpg --full-generate-key            # RSA 4096, no expiry or 2y
gpg --list-secret-keys --keyid-format=long
gpg --armor --export-secret-keys <KEY_ID> > signing-key.asc
gpg --keyserver keys.openpgp.org --send-keys <KEY_ID>
gpg --keyserver keyserver.ubuntu.com --send-keys <KEY_ID>
```

Keep `signing-key.asc` and its passphrase out of the repo.

### 1.3 GitHub repository

Create `https://github.com/emma-labs/quantum-shield-crypto-starter` and push `main`. Enable:

- Settings → Pages → Source: **GitHub Actions**
- Settings → Branches → protect `main` (require PR + passing CI)

### 1.4 GitHub Actions secrets

Settings → Secrets and variables → Actions → **New repository secret**:

| Name | Value |
|---|---|
| `OSSRH_USERNAME` | Sonatype Jira username (or user token name) |
| `OSSRH_PASSWORD` | Sonatype Jira password (or user token) |
| `SIGNING_KEY` | Full contents of `signing-key.asc` (ASCII-armored) |
| `SIGNING_PASSWORD` | Passphrase for that key |

### 1.5 Repo housekeeping

- Add `LICENSE` (Apache-2.0) at repo root.
- Generate the Gradle wrapper once: `gradle wrapper --gradle-version 8.10` and commit `gradlew`, `gradlew.bat`, `gradle/wrapper/`.
- Verify `./gradlew build` passes locally.

---

## 2. Cutting a release

```bash
# 1. Make sure main is green
git checkout main && git pull
./gradlew build

# 2. Tag (Conventional Commits + semver). The leading 'v' is required.
git tag -a v1.0.0 -m "Release 1.0.0"
git push origin v1.0.0
```

That push fires [`.github/workflows/release.yml`](../.github/workflows/release.yml), which:

1. Sets `RELEASE_VERSION` from the tag (`v1.0.0` → `1.0.0`).
2. Runs `./gradlew -Pversion=1.0.0 publish` — builds, signs, uploads the four published modules to OSSRH staging.
3. Builds the MkDocs site and deploys to the `gh-pages` branch.

### 2.1 Promote the staging repo to Maven Central

OSSRH staging deploys are NOT automatically released. After the workflow succeeds:

1. Log in to <https://s01.oss.sonatype.org>.
2. Staging Repositories → find your `devemma-NNNN` repo.
3. **Close** → wait for validation (sources, javadoc, signatures, POM rules).
4. **Release** → wait ~15–30 minutes for sync to Maven Central.

To automate, add the [`io.github.gradle-nexus.publish-plugin`](https://github.com/gradle-nexus/publish-plugin) and replace the manual close/release with `./gradlew closeAndReleaseStagingRepository`.

### 2.2 Verifying the release

```bash
# Once sync completes (https://repo1.maven.org/maven2/dev/emma/starter/)
curl -sI https://repo1.maven.org/maven2/dev/emma/starter/1.0.0/starter-1.0.0.pom
```

Or pull it into a throwaway Gradle project:

```kotlin
repositories { mavenCentral() }
dependencies { implementation("dev.rukoni:starter:1.0.0") }
```

---

## 3. Publishing snapshots

Snapshots go to the OSSRH snapshot repo automatically when version ends in `-SNAPSHOT`:

```bash
./gradlew -Pversion=1.1.0-SNAPSHOT publish
```

Consumers add:

```kotlin
repositories {
    maven("https://s01.oss.sonatype.org/content/repositories/snapshots/")
}
dependencies { implementation("dev.rukoni:starter:1.1.0-SNAPSHOT") }
```

---

## 4. Docs site

The release workflow runs `mkdocs gh-deploy --force` after publishing. The site is served from the `gh-pages` branch at:

```
https://emma-labs.github.io/quantum-shield-crypto-starter/
```

To preview locally:

```bash
pip install mkdocs-material
mkdocs serve
```

---

## 5. Consumer install (after release)

```kotlin
repositories { mavenCentral() }

dependencies {
    implementation("dev.rukoni:starter:1.0.0")

    // Pick exactly one KMS adapter:
    runtimeOnly("dev.rukoni:adapter-vault:1.0.0")      // production
    // implementation("dev.rukoni:adapter-inmemory:1.0.0")  // dev/tests only
}
```

Then annotate a JPA field with `@EphemeralSecure` and set `quantum-shield.kms.provider` in `application.yml`. See [quickstart.md](quickstart.md).

---

## 6. Rollback

A released Maven Central artifact **cannot be deleted or overwritten**. If a release is broken:

1. Publish a fixed `1.0.1` immediately.
2. Document the bad version's defect in `CHANGELOG.md` and the GitHub Release notes.
3. Optionally yank from the dependency-vulnerability databases (GitHub Security Advisory).

---

## 7. Pre-release checklist

- [ ] CI green on `main`
- [ ] `CHANGELOG.md` updated under the new version heading
- [ ] `THREAT_MODEL.md` reviewed for any new attack surface
- [ ] External security review sign-off (for `1.0.0` and any crypto-affecting change)
- [ ] Sample app verified end-to-end against both `inmemory` and `vault` profiles
- [ ] JMH benchmark within the < 200 µs target
- [ ] `git tag` follows `vX.Y.Z` (semver) — release workflow only triggers on this pattern
