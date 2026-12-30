<img src="docs/FoldIME.svg" width="88" alt="FoldIME">

# FoldIME · 0.4.0-beta.1

[日本語](README.ja.md) · [Download APK](https://github.com/pinshooo/FoldIME/releases/download/v0.4.0-beta.1/FoldIME-v0.4.0-beta.1-release.apk) · [Release notes](https://github.com/pinshooo/FoldIME/releases/tag/v0.4.0-beta.1) · [OriginSplit](https://github.com/pinshooo/OriginSplit)

FoldIME switches your Android keyboard when you fold or unfold your phone. For example, use Gboard on the inner display and Simeji on the cover. Pick any two keyboards you trust and have already enabled. **No root or Shizuku required.** Initial setup requires a computer and a one-time ADB permission grant.

## Compatibility

| Device or condition | Evidence |
| --- | --- |
| vivo X Fold6, Chinese OriginOS 7 | Tested on hardware with development builds. Both directions, lock and unlock, and background switching worked. |
| Other foldables, including other vivo devices and global ROMs | Untested. Android 11 or newer and two distinct display resolutions are required. |
| Long idle periods on battery and power consumption | Still being evaluated. A 30-minute screen-off test used USB power. |

The signed beta uses the tested 0.4.0 application code. The dedicated release APK has not been installed on the test phone. This is an unofficial beta.

## Screenshots

<img src="docs/screenshots/inner.png" width="59%" alt="Inner display with keyboard controls and setup side by side"> <img src="docs/screenshots/outer.png" width="28%" alt="Cover display with stacked cards">

Japanese UI on the X Fold6, build 0.4.0. The layout follows available width, including in split screen. English and Japanese are supported.

## How it works

- Save the display size and keyboard for each position. Test either keyboard directly.
- A foreground service listens for display changes. It compares physical resolutions independent of orientation, waits for the display to settle and skips unknown or inactive displays. It does not poll continuously or measure hinge angle.
- Check monitoring, permissions and local diagnostics. Tap the notification or app icon to reopen FoldIME. Its settings are hidden from Recents.

## Install and grant access

**Already using a development APK?** The signing key changed. You cannot update a debug build in place. Record your two keyboards, turn switching off and select a working keyboard before uninstalling the old app. Uninstalling removes local settings and logs. Install the beta and repeat setup. Keep your current build if you are not ready to migrate.

1. Download [FoldIME-v0.4.0-beta.1-release.apk](https://github.com/pinshooo/FoldIME/releases/download/v0.4.0-beta.1/FoldIME-v0.4.0-beta.1-release.apk) from the [pre-release](https://github.com/pinshooo/FoldIME/releases/tag/v0.4.0-beta.1). On the phone, tap the APK and allow installation from that source if prompted. You can turn that permission off afterwards. The source archives are for developers.
2. On a trusted computer, download [Google Android SDK Platform-Tools](https://developer.android.com/tools/releases/platform-tools) for your OS and extract the ZIP. ADB is the tool that sends commands to the connected phone.
3. On the phone, open **Settings → About phone** and tap the build number seven times to enable Developer options. Names vary by device. Find **USB debugging** in Developer options and enable it. Connect one phone with a data cable, unlock it and approve the computer key only for your trusted computer.
4. On Windows, open the extracted folder containing `adb.exe`. Type `powershell` in the File Explorer address bar and press Enter. On macOS or Linux, open Terminal in the folder containing `adb` and replace `.\adb` with `./adb` below. Run the first command.

```powershell
.\adb devices
```

Wait for one device with status `device`. If it says `unauthorized`, unlock the phone, accept the prompt and retry. If the list is empty, check the cable, USB mode and [Windows USB driver](https://developer.android.com/studio/run/oem-usb).

5. Review the permission first. [WRITE_SECURE_SETTINGS](https://developer.android.com/reference/android/Manifest.permission#WRITE_SECURE_SETTINGS) grants broad access to protected system settings. FoldIME only writes the default keyboard setting. Grant it only to a build you trust.

```powershell
.\adb shell pm grant dev.foldime android.permission.WRITE_SECURE_SETTINGS
```

No output usually means success. Open FoldIME and check **ADB permission → Granted**. If the grant fails, check the package is installed for the active user and that your OS permits this command. You can now disconnect and disable USB debugging. See the [ADB guide](https://developer.android.com/tools/adb).

## Configure the keyboards

1. Leave automatic switching **off**. Enable both keyboards under System settings → System keyboards. Avoid voice-only input services.
2. Unfold the phone. In **Unfolded**, tap **Save display**, then tap the keyboard field and choose your keyboard.
3. Fold the phone. Repeat in **Folded**. Use **Test switch** to try each selection. This changes the current keyboard immediately.
4. Complete the OriginOS steps below if applicable. Allow notifications and enable **Automatic switching**. Open an empty note, fold and unfold, and pause briefly at each position.

### Required on OriginOS

- Open **Auto-start** under Background activity and enable FoldIME. This permits monitoring to resume after a reboot and first unlock or an APK update.
- Open **Background power** and allow background power usage for FoldIME to prevent monitoring from freezing.
- Open **Notification settings** to allow the monitoring notification. **Check manually** means the OEM setting cannot be read reliably. Confirm it in the system list. Android battery optimization is a separate setting.

These steps were verified on the Chinese X Fold6. Menu names and shortcuts may differ. If a shortcut fails, search system settings for the corresponding control.

## Troubleshooting and removal

| Symptom | What to check |
| --- | --- |
| Display unknown | Register both screens while lit. Register again after a resolution change. Identical resolutions cannot be distinguished. |
| Wrong keyboard or no change | Check the ADB grant and enabled keyboards, then test manually. A keyboard already on screen may need to be reopened. A manual change can persist until the next display transition. |
| Monitoring stopped | Check both OriginOS permissions. Reopen FoldIME after an explicit force stop. OS restrictions can still prevent background operation. |
| Missing notification | Check the app and monitoring channel. Check service status in FoldIME separately. |

To stop, disable automatic switching and select your preferred keyboard manually. To revoke access, reconnect with USB debugging enabled and run the command below. Disable USB debugging again afterwards.

```powershell
.\adb shell pm revoke dev.foldime android.permission.WRITE_SECURE_SETTINGS
```

## Privacy, verification and building

FoldIME does not capture typed text or request Internet access. It stores preferences and up to 60 diagnostic lines locally and also writes to Android logs. Review keyboard IDs, timestamps and process details before sharing diagnostics.

- Application ID `dev.foldime`, version code 9
- APK SHA-256 `3dde4168893160df13ba1d69439cc5680cbacf625b83156cf95d7529aa63e068`
- Signing certificate SHA-256 `6add0a019ad4f8b2acf49e8236eeae4b46101c2d7e3898b19b24dab9315ca294`

On Windows, run `Get-FileHash .\FoldIME-v0.4.0-beta.1-release.apk -Algorithm SHA256` in the download folder and compare the result. To inspect the signer with Android SDK Build Tools, run `apksigner verify --print-certs FoldIME-v0.4.0-beta.1-release.apk`.

Tested build environment: JDK 25, Android SDK 37, Build Tools 36.0.0. Set `JAVA_HOME` and `ANDROID_HOME` and run:

```powershell
.\gradlew.bat :app:assembleRelease :app:testDebugUnitTest :app:lintRelease
```

This produces an unsigned release. The private signing key is not included. Use `:app:assembleDebug` for a local build.

[MIT](LICENSE) for original code · [Third-party notices](THIRD_PARTY_NOTICES.md) · [OriginSplit](https://github.com/pinshooo/OriginSplit) for split-screen compatibility on supported devices.
