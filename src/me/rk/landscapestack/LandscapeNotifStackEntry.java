package me.rk.landscapestack;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/**
 * Headless LSPosed module: enables ColorOS stacked notifications in Landscape mode.
 * Scope: com.android.systemui. Active immediately when enabled in LSPosed.
 */
public class LandscapeNotifStackEntry implements IXposedHookLoadPackage {
    private static final String TAG = "LandscapeNotifStack";

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) {
        if (lpparam == null || !"com.android.systemui".equals(lpparam.packageName)) return;

        try {
            ClassLoader cl = lpparam.classLoader;
            if (cl == null) {
                XposedBridge.log(TAG + ": ERROR - SystemUI ClassLoader is null, aborting safely (no changes applied).");
                return;
            }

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
                Class<?> cls;
                try {
                    cls = XposedHelpers.findClassIfExists(clsName, cl);
                } catch (Throwable t) {
                    XposedBridge.log(TAG + ": Class lookup failed for " + clsName + ": " + t.getMessage());
                    continue;
                }
                if (cls == null) {
                    XposedBridge.log(TAG + ": Class not found on this ROM: " + clsName);
                    continue;
                }

                Method[] methods;
                try {
                    methods = cls.getDeclaredMethods();
                } catch (Throwable t) {
                    XposedBridge.log(TAG + ": Failed to inspect methods of " + clsName + ": " + t.getMessage());
                    continue;
                }

                for (Method m : methods) {
                    if (m.getReturnType() != boolean.class) continue;
                    if (Modifier.isAbstract(m.getModifiers()) || m.isBridge() || m.isSynthetic()) continue;

                    String name = m.getName();
                    XC_MethodHook hook = null;
                    if (name.contains("StackedNotification") || name.contains("Enable")
                            || name.contains("Support") || name.contains("Portrait")) {
                        hook = returnTrue;
                    } else if (name.contains("Landscape")) {
                        hook = returnFalse;
                    }

                    if (hook != null) {
                        try {
                            XposedBridge.hookMethod(m, hook);
                            hooked++;
                        } catch (Throwable t) {
                            XposedBridge.log(TAG + ": Failed to hook " + cls.getSimpleName() + "." + name + ": " + t.getMessage());
                        }
                    }
                }
            }

            if (hooked == 0) {
                XposedBridge.log(TAG + ": ERROR - No compatible stacked-notification methods found on this ROM. Module is inactive (no changes applied).");
            } else {
                XposedBridge.log(TAG + ": Loaded in com.android.systemui (hooked " + hooked + " method(s))");
            }
        } catch (Throwable t) {
            XposedBridge.log(TAG + ": Unexpected error during init (no changes applied): " + t);
        }
    }
}
