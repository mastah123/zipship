# Testing checklist (0.3.0)

## Build
- [ ] The workflow passes and uploads `ZipShip-apk`.
- [ ] The APK installs; Settings shows 0.3.0.
- [ ] Updating over the previous version keeps projects and the token.

## Setup and token
- [ ] File access shows as allowed after returning from system settings.
- [ ] A wrong token is rejected and not saved.
- [ ] A valid token is saved and still works after restarting the app.
- [ ] Remove asks first, then clears the token.

## Projects
- [ ] "Choose from GitHub" lists and searches repositories.
- [ ] Cloning into a new empty folder works for a private repository.
- [ ] An existing clone of the same repository is accepted without re-cloning.
- [ ] A non-empty non-Git folder, a wrong repository and a wrong branch are rejected.
- [ ] Cancelling a clone leaves the folder empty.
- [ ] Airplane mode shows a readable error.

## Tabs
- [ ] Switching, closing and reopening tabs works.
- [ ] Open tabs and the selected tab return after restarting.
- [ ] Edit saves changes; Remove keeps files on the phone.

## Import
- [ ] Share a zip from Claude, use "Open with", and use "Choose zip".
- [ ] A project appears as a direct share target (device dependent).
- [ ] Manual mode lists changes and opens diffs; the folder is unchanged until Commit & Push.
- [ ] Auto mode counts down; Cancel, editing the message or leaving the app stops it.
- [ ] A blank message uses the default; `COMMIT_MESSAGE.txt` prefills it.
- [ ] Removed files are deleted; `.github/` and ignored files remain.
- [ ] A workflow change, a `.pem` file or many deletions require the checkbox.
- [ ] Pushing without network offers Retry push, and retrying works.
- [ ] A manually edited file in the folder blocks the import until confirmed discard.
- [ ] The zip is deleted after pushing, or a message says it couldn't be.

## Builds
- [ ] After a push the build appears and finishes, also with ZipShip in the background.
- [ ] Notifications arrive and open the right project.
- [ ] A broken build shows the job, step and error lines; View, Copy, Share and "Copy error for Claude" work.
- [ ] "Re-run failed jobs" starts a new attempt.
- [ ] A passed build downloads the APK and shows the pop-up; X closes it and Install stays in the project.
- [ ] Install works, including the first "allow from this source" step.
- [ ] On mobile data the download waits; "Download now" and the setting both work.
- [ ] A repository without a matching workflow shows "no run" after about 3 minutes.
- [ ] Tab dots match building, passed, failed and uncommitted states.

## Display
- [ ] Light and dark mode are readable.
- [ ] Rotation and the keyboard don't hide controls.
