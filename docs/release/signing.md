# Signing a release for Google Play

Status: the build is ready to sign; the key and the Play Console steps are the owner's.

FourSite uses **Play App Signing**: Google keeps the key that signs the app people install, and you keep a separate **upload key** that proves a bundle came from you. If the upload key is ever lost, Google can reset it, so losing it doesn't lose the app.

Claude never makes, sees, or stores the key or its passwords. Everything below is done by you.

## How the build signs

- `app/build.gradle.kts` signs the release build when four environment values are set: `FOURSITE_KEYSTORE_FILE`, `FOURSITE_KEYSTORE_PASSWORD`, `FOURSITE_KEY_ALIAS`, and `FOURSITE_KEY_PASSWORD`. Without them, the release build is made unsigned and every other build works as before.
- The release bundle has to include the private puzzle pack, so it's built in the private `foursite-puzzles` repo by the **Build a signed release** workflow. That workflow runs only when you start it by hand. It fills the four values from that repo's secrets, builds the bundle, checks that it's signed, and keeps it as a download. It uploads nothing to Google Play.

## Steps

### 1. Make the upload key (once)

On your own computer, in a terminal with Java installed (Android Studio includes it):

```
keytool -genkeypair -v -keystore foursite-upload.jks -alias upload -keyalg RSA -keysize 4096 -validity 10000
```

It asks for a password for the file, your name and location for the certificate, and a password for the key. Then:

- Save `foursite-upload.jks` and both passwords in your password manager, and keep a second copy of the file somewhere safe.
- Never add the file to either repo.

Android Studio can do the same thing: **Build > Generate Signed App Bundle or APK > Create new**.

### 2. Turn the key file into text for GitHub

Pick the line for your computer:

- **Mac:** `base64 -i foursite-upload.jks | pbcopy` (copies it)
- **Windows PowerShell:** `[Convert]::ToBase64String([IO.File]::ReadAllBytes("foursite-upload.jks")) | Set-Clipboard`
- **Linux:** `base64 -w0 foursite-upload.jks`

### 3. Add four secrets to the private repo

In **foursite-puzzles** on GitHub: **Settings > Secrets and variables > Actions > New repository secret**. Add:

| Secret | What to paste |
| --- | --- |
| `FOURSITE_UPLOAD_KEYSTORE_BASE64` | The text from step 2 |
| `FOURSITE_KEYSTORE_PASSWORD` | The file password from step 1 |
| `FOURSITE_KEY_ALIAS` | `upload` (or the alias you chose) |
| `FOURSITE_KEY_PASSWORD` | The key password from step 1 |

### 4. Build the signed bundle

In **foursite-puzzles**: **Actions > Build a signed release > Run workflow**. When it finishes, download **foursite-release-aab** from the run's page. It holds `app-release.aab`.

### 5. Upload to Play and turn on Play App Signing

In Play Console, after the app is created:

1. Go to **Test and release > Testing > Closed testing** (or Internal testing for a first try) and create a release.
2. When Play asks about app signing, choose **Use Google-generated key**. This turns on Play App Signing.
3. Upload `app-release.aab`. Play records your upload key from this first bundle.

### Each later release

- Raise `versionCode` (and usually `versionName`) in `app/build.gradle.kts`. Play refuses a bundle whose version code it has already seen.
- Run the workflow again and upload the new bundle.

## If something goes wrong

- **The workflow stops at "Put the upload key in place":** a secret is missing or misnamed. Check the four names in step 3.
- **"Keystore was tampered with, or password was incorrect":** the file password secret doesn't match.
- **Lost the upload key:** in Play Console, **Test and release > App integrity > App signing** has a request to reset the upload key.
