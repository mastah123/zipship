# ZipShip

A personal Android app that takes a full-project zip, commits it to GitHub and fetches the GitHub Actions build. Built with Kotlin, Jetpack Compose (Material 3) and JGit.

**Version:** 0.3.0 · **Requires:** Android 11+

## Features

| Available now | Planned |
|---|---|
| Guided first-run setup, encrypted GitHub token | 0.4.0: history, undo, auto-detect, pinning, APK history, app lock, backup, dry run |
| Zip via share (including direct project targets), "Open with" or file picker | |
| Validated clean extraction with an editable keep list | |
| Manual review with diffs, or Auto with a 5-second cancel | |
| Safety stops for mass deletion, possible secrets and workflow changes | |
| Multiple projects in tabs with status dots, repository picker, cloning | |
| Build watching in the background with notifications | |
| Failed step, error lines, full log, "Copy error for Claude", re-run | |
| Artifact download (Wi-Fi by default) and APK install | |

## Using it
1. Share a full-project zip to ZipShip, or choose it from a project tab.
2. ZipShip checks the zip, pulls from GitHub and compares files. The folder is not changed yet.
3. Review, then **Commit & Push**. The zip is deleted after a successful push when Android allows it.

- A single wrapper folder is removed. `COMMIT_MESSAGE.txt` at the root becomes the suggested message and is not committed.
- Clean extraction deletes tracked files missing from the zip, except the keep list. Ignored files already on the phone are never deleted or overwritten.
- Pushes are never forced. Commits use the author `ZipShip <zipship@localhost>`.
- After a push, ZipShip watches every workflow run for that commit. A downloaded APK shows an install pop-up; Android asks you to confirm.
- Secret detection is a heuristic and cannot catch everything.

## Setup (phone only)

### 1. Signing secrets
In the GitHub repository: **Settings → Secrets and variables → Actions → New repository secret**.

| Secret | Value |
|---|---|
| `SIGNING_KEYSTORE_BASE64` | The keystore file, Base64 encoded |
| `SIGNING_STORE_PASSWORD` | Keystore password |
| `SIGNING_KEY_ALIAS` | Key alias |
| `SIGNING_KEY_PASSWORD` | Key password |

Keep a private backup of the keystore. Without it, new builds can't update an installed app.

To create your own key in [Termux](https://termux.dev):

```sh
pkg install openjdk-17
keytool -genkeypair -keystore release.jks -storetype PKCS12 -alias zipship \
  -keyalg RSA -keysize 3072 -validity 10000 -dname "CN=ZipShip"
base64 -w0 release.jks
```

With PKCS12, the key password is the same as the keystore password.

### 2. First upload
Create an empty repository on GitHub, unzip this project, then in Termux:

```sh
pkg install git
termux-setup-storage
cd ~/storage/downloads/zipship      # folder containing this README
git config --global --add safe.directory "$PWD"
git init -b master
git add .
git commit -m "Initial release 0.1.0"
git remote add origin https://github.com/YOUR_NAME/YOUR_REPO.git
git push -u origin master
```

Set `user.name` and `user.email` with `git config` if asked. At the password prompt, paste a token.

### 3. Install
Open **Actions → Build APK**, download the `ZipShip-apk` artifact, unzip it and install the APK.

### 4. Token
Create a fine-grained token limited to your repositories with **Contents**, **Workflows** and **Actions** set to read and write. Paste it into the app.

## Permissions and privacy
- **Internet:** talk to GitHub.
- **All files access:** work with project folders you choose.
- **Network state:** hold downloads on mobile data.
- **Notifications, foreground service:** watch builds and report results.
- **Install unknown apps:** open the installer for your own build.

ZipShip sets `core.filemode` and `core.symlinks` to `false` in project clones because phone storage supports neither.

Projects and the encrypted token stay on the device and are excluded from backups. The app contacts only GitHub.

## Development

```sh
gradle testReleaseUnitTest assembleRelease   # JDK 17, Gradle 8.14.3, Android SDK 35
```

See [docs/TESTING.md](docs/TESTING.md) and [CHANGELOG.md](CHANGELOG.md).

## License
[MIT](LICENSE)
