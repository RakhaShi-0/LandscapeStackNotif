# ColorOS Landscape Notif Stack

A lightweight, headless LSPosed module that enables ColorOS's native **stacked notifications** in **Landscape** mode.

## What it does

Starting with **ColorOS 16.1** (including **ColorOS 16.0.7** builds that include ColorOS 16.1 features), SystemUI introduces native stacked notifications in the notification shade—but restricts them to Portrait orientation by default.

**Landscape Notif Stack** lifts that restriction so stacked notifications work in Landscape mode as well. It is a **headless module** (no launcher icon or settings UI): once enabled in LSPosed, it works automatically.

## Screenshot

<p align="center">
  <img src="screenshots/landscape_stack.jpg" width="600" alt="Landscape Notif Stack Preview" />
</p>

## Requirements

- Root (Magisk, KernelSU, KernelSU-Next, or APatch)
- LSPosed (Scope: **System UI** / `com.android.systemui`)
- ColorOS 16.1 (or ColorOS 16.0.7+ with native notification stack) / OxygenOS / realme UI
- Restart SystemUI after enabling the module

> [!NOTE]
> Future ColorOS versions (e.g., ColorOS 17+) are untested and may not be compatible if OPPO refactors or renames the internal SystemUI notification stack classes/methods.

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

If the target classes or methods are not present on your ROM (e.g., older ColorOS versions without native notification stack), the module logs an error in LSPosed and does **not** modify SystemUI or cause crashes.

## License

Licensed under **GPL-3.0-or-later**. See [LICENSE](LICENSE) for details.
