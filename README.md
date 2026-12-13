# ColorOS Landscape Notif Stack

A lightweight, headless LSPosed module that enables ColorOS's native **stacked notifications** in **Landscape** mode.

## What it does

Starting with **ColorOS 16.1** (including **ColorOS 16.0.7** builds that include ColorOS 16.1 features), SystemUI introduces native stacked notifications in the notification shade—but restricts them to Portrait orientation by default.

**Landscape Notif Stack** lifts that restriction so stacked notifications work in Landscape mode as well. It is a **headless module** (no launcher icon or settings UI): once enabled in LSPosed, it works automatically.

## Requirements

- Root (Magisk, KernelSU, KernelSU-Next, or APatch)
- LSPosed (Scope: **System UI** / `com.android.systemui`)
- ColorOS 16.1+ (or ColorOS 16.0.7+ with native notification stack) / OxygenOS / realme UI
- Restart SystemUI after enabling the module

## Tested on

- ColorOS 16.0.7 (with ColorOS 16.1 notification stack)
- KernelSU-Next
- LSPosed

## How it works

[`LandscapeNotifStackEntry`](src/me/rk/landscapestack/LandscapeNotifStackEntry.java) hooks boolean methods inside `com.android.systemui` on:

- `com.oplus.systemui.notification.stackednotification.OplusStackedNotificationExImpl`
- `com.oplus.systemui.notification.stackednotification.ruler.ShadeNotificationStackedRuler`
- `com.oplus.systemui.notification.stackednotification.NotificationStackedRuler`

Specifically:
- Methods containing `StackedNotification`, `Enable`, `Support`, or `Portrait` are hooked to return `true`.
- Methods containing `Landscape` are hooked to return `false` (bypassing landscape-disable checks).

## Building from source

Requires Java 11+, Android `d8`, `aapt2`, `apksigner`, and Xposed API stubs:

```bash
rm -rf build && mkdir -p build/classes build/dex build/out
javac --release 11 -cp "<path-to-xposed-stubs>" -d build/classes src/me/rk/landscapestack/LandscapeNotifStackEntry.java
d8 --min-api 30 --output build/dex $(find build/classes -name "*.class")
aapt2 compile --dir res -o build/res_flat.zip
aapt2 link --auto-add-overlay -o build/out/unsigned.apk -I /system/framework/framework-res.apk --manifest AndroidManifest.xml -A assets -R build/res_flat.zip
# Add build/dex/classes.dex into build/out/unsigned.apk and sign with apksigner
```

## License

Licensed under **GPL-3.0-or-later**. See [LICENSE](LICENSE) for details.
