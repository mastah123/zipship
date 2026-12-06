# ZipShip

A personal Android app that takes a full-project zip, commits it to GitHub and fetches the GitHub Actions build. Built with Kotlin, Jetpack Compose (Material 3) and JGit.

**Version:** 0.1.0 · **Requires:** Android 11+

## Features

| Available now | Planned |
|---|---|
| Guided first-run setup | 0.2.0: zip sharing, safe extraction, review, commit and push |
| GitHub token encrypted with Android Keystore | 0.3.0: build status, error logs, notifications, APK download and install |
| Multiple projects in tabs | 0.4.0: history, undo, auto-detect, pinning, APK history, app lock, backup, dry run |
| Pick from your GitHub repositories | |
| Clone into an empty folder or reuse a clone | |
| Local clone status | |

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

ZipShip sets `core.filemode` and `core.symlinks` to `false` in project clones because phone storage supports neither.

Projects and the encrypted token stay on the device and are excluded from backups. The app contacts only GitHub.

## Development

```sh
gradle testReleaseUnitTest assembleRelease   # JDK 17, Gradle 8.14.3, Android SDK 35
```

See [docs/TESTING.md](docs/TESTING.md) and [CHANGELOG.md](CHANGELOG.md).

## License
[MIT](LICENSE)
