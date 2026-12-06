# Testing checklist (0.1.0)

## Build
- [ ] The workflow passes and uploads `ZipShip-apk`.
- [ ] The APK installs; Settings shows 0.1.0.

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

## Display
- [ ] Light and dark mode are readable.
- [ ] Rotation and the keyboard don't hide controls.
