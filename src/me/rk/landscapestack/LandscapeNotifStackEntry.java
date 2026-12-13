package me.rk.landscapestack;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

import java.lang.reflect.Method;

/**
 * Headless LSPosed module: enables ColorOS stacked notifications in Landscape mode.
 * Scope: com.android.systemui. Active immediately when enabled in LSPosed.
 */
public class LandscapeNotifStackEntry implements IXposedHookLoadPackage {
    private static final String TAG = "LandscapeNotifStack";

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) {
        if (!"com.android.systemui".equals(lpparam.packageName)) return;
        ClassLoader cl = lpparam.classLoader;

        String[] targetClasses = new String[] {
            "com.oplus.systemui.notification.stackednotification.OplusStackedNotificationExImpl",
            "com.oplus.systemui.notification.stackednotification.ruler.ShadeNotificationStackedRuler",
            "com.oplus.systemui.notification.stackednotification.NotificationStackedRuler"
        };

        XC_MethodHook returnTrue = new XC_MethodHook() {
            @Override
            protected void afterHookedMethod(MethodHookParam param) {
                param.setResult(Boolean.TRUE);
            }
        };
        XC_MethodHook returnFalse = new XC_MethodHook() {
            @Override
            protected void afterHookedMethod(MethodHookParam param) {
                param.setResult(Boolean.FALSE);
            }
        };

        int hooked = 0;
        for (String clsName : targetClasses) {
            try {
                Class<?> cls = XposedHelpers.findClass(clsName, cl);
                for (Method m : cls.getDeclaredMethods()) {
                    if (m.getReturnType() != boolean.class) continue;
                    String name = m.getName();
                    if (name.contains("StackedNotification") || name.contains("Enable")
                            || name.contains("Support") || name.contains("Portrait")) {
                        XposedBridge.hookMethod(m, returnTrue);
                        hooked++;
                    } else if (name.contains("Landscape")) {
                        XposedBridge.hookMethod(m, returnFalse);
                        hooked++;
                    }
                }
            } catch (Throwable t) {
                XposedBridge.log(TAG + ": Skip " + clsName + ": " + t.getMessage());
            }
        }
        XposedBridge.log(TAG + ": Loaded in com.android.systemui (hooked " + hooked + " method(s))");
    }
}
