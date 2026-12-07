# Changelog

Format: [Keep a Changelog](https://keepachangelog.com/en/1.1.0/). Versioning: [Semantic Versioning](https://semver.org/).

## [0.9.0] - 2026-12-07

### Added
- "How to get a token" guide in setup and Settings: links to create a GitHub account and the token page, expiration advice (30, 60 or 90 days), step by step instructions and a copyable permission list (Contents and Workflows: read and write, Actions: read).
- ZipShip shows the days left before the token expires, and warns on the Projects screen a week before.
- Details shows the latest build's version name and code, commit, time, and whether the installed app is up to date. The version is remembered after the APK is deleted.
- Install apps appears as a permission.

### Changed
- All permissions (All files access, Install apps, Notifications) are grouped in one Permissions section, with a hint on what to switch on.
- The + in Active is gone; adding a project stays in Projects.
- Cleaner project header (repo and branch on one chip), flat titled sections instead of boxes, and icons on action buttons.
- The "GitHub denied the request" message now names the permissions to check.

## [0.8.0] - 2026-12-07

### Added
- After an app from a downloaded APK is installed, ZipShip asks whether to delete the APK. The "Ready to install" pop-up also has a Delete APK button. If the app is already installed, the Build tab shows "Already installed" and a Delete APK button.
- "Clear downloads" in the Build tab deletes the project's downloaded APKs, including saved earlier builds. Build results and commit history are kept.
- When the zip contains COMMIT_MESSAGE.txt, the review shows "Commit message detected" and asks whether to commit and push now with it.

### Changed
- The project header card (name, repo and branch chips, Import zip button) now lives inside the Import tab.
- "Download again" is available for every passed build, also after the APK was deleted.
- New permission: QUERY_ALL_PACKAGES, used only to check whether the app in a downloaded APK is installed.

## [0.7.0] - 2026-12-07

### Changed
- Bottom navigation is now Projects, Active and Settings. **Projects** lists every saved repo (tap to open it as a tab; a row menu has Open, Edit and Remove). **Active** shows the open project tabs.
- Tapping the already-active project tab opens a dropdown: Pin/Unpin, Move left, Move right, Close tab, Edit project.
- Each project now has Details, Import, Build and History tabs. History moved from the bottom bar into the project.
- The "Saved projects" section and the old project menu are gone.

### Added
- Details tab: local clone state with Refresh, a summary of the project settings with an Edit button, and the latest build status.

## [0.6.1] - 2026-12-07

### Fixed
- Build error in the Import tab (wrong argument passed to the commit mode chips).

## [0.6.0] - 2026-12-07

### Changed
- New project screen: a header with repo, branch and status chips and one main **Import zip** button.
- Each project has **Import** and **Build** tabs. Clone details, History, Pin, Move, Edit, Close tab and Remove moved into the project menu.
- Build results show status chips with icons.
- Imports show a step tracker: Check zip, Sync, Scan, Review, Push.
- Bottom navigation: Projects, History and Settings. History shows the open project's commits.
- Messages appear as snackbars instead of inline text.

### Added
- Friendly empty states for no projects, no zip, no build, no commits and no open project.

## [0.5.0] - 2026-12-06

### Changed
- Commits are now made as your GitHub username with its private no-reply email.
- Rechecking a build whose APK is already on the phone no longer downloads it again; a "Download again" button is available.
- Loading states use placeholder cards and labeled progress bars throughout.

### Added
- A note about `COMMIT_MESSAGE.txt` under the Auto option, in the review screen and in project settings.

## [0.4.1] - 2026-12-06

### Fixed
- `.gitignore` excluded every folder named `build`, so the `build` source packages were missing from GitHub and the app didn't compile.

## [0.4.0] - 2026-12-06

### Added
- Commit history with build results, and undo through a revert commit.
- Project auto-detection for shared zips.
- Pin and reorder project tabs.
- The last 3 downloaded builds are kept and can be installed again.
- Optional app lock with fingerprint or screen lock.
- Export and import of project settings, without the token.
- Dry run that previews an import without applying it.

## [0.3.0] - 2026-12-06

### Added
- Background watching of all workflow runs for a pushed commit, with notifications.
- Failed job and step, error lines, full log view, copy, share, "Copy error for Claude" and re-run.
- Artifact download and unpacking, APK install pop-up, Wi-Fi-only default with a mobile data setting.
- Tab status dots for building, passed, failed and uncommitted changes.

## [0.2.0] - 2026-12-06

### Added
- Zip input from the share menu, direct project share targets, "Open with" and a file picker.
- Zip validation, wrapper folder removal and `COMMIT_MESSAGE.txt` support.
- Clean extraction with keep list and protection of ignored files.
- Manual review with change summary and diffs; Auto mode with a 5-second cancel.
- Pull before import, commit and push without force, retry and confirmed discard.
- Warnings for mass deletion, possible secrets and workflow changes.
- Per-project import settings and zip deletion after a successful push.

## [0.1.0] - 2026-12-06

### Added
- First-run setup for file access, GitHub token and first repository.
- GitHub token check, encrypted storage and removal.
- Multiple projects with persistent tabs.
- Repository picker, folder picker, cloning with progress and cancel, reuse of existing clones.
- Local clone status.
- GitHub Actions workflow producing a signed APK.
