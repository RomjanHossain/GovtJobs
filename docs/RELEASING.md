# Releasing

The `Release APK` workflow (`.github/workflows/release.yml`) builds a signed
release APK and publishes it as a GitHub Release. It runs when a `v*` tag is
pushed, or manually from **Actions → Release APK → Run workflow** (the tag is
created at the selected commit if it does not exist yet).

## Required repository secrets

| Secret | Value |
| --- | --- |
| `RELEASE_KEYSTORE_BASE64` | The signing keystore, base64-encoded |
| `RELEASE_STORE_PASSWORD` | Keystore password |
| `RELEASE_KEY_ALIAS` | Key alias inside the keystore |
| `RELEASE_KEY_PASSWORD` | Password for that key |

Add them under **Settings → Secrets and variables → Actions → New repository secret**.

## Encoding the keystore

PowerShell:

```powershell
[Convert]::ToBase64String([IO.File]::ReadAllBytes("release.jks"))
```

bash:

```bash
base64 -w0 release.jks
```

## Cutting a release

```bash
git tag v1.0.0
git push origin v1.0.0
```

Or run the workflow manually with the tag as input.

## Building and signing locally

Without the signing environment variables `assembleRelease` produces an
unsigned APK. To sign locally, set them before building:

```powershell
$env:RELEASE_STORE_FILE="C:\path\to\release.jks"
$env:RELEASE_STORE_PASSWORD="..."
$env:RELEASE_KEY_ALIAS="..."
$env:RELEASE_KEY_PASSWORD="..."
.\gradlew.bat :app:assembleRelease
```

The signed APK is written to `app/build/outputs/apk/release/app-release.apk`.
