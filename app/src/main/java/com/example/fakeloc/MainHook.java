package com.example.fakeloc;

import android.location.Location;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.telephony.TelephonyManager;

import java.util.ArrayList;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XC_MethodReplacement;
import de.robv.android.xposed.XSharedPreferences;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class MainHook implements IXposedHookLoadPackage {

    private static final String SELF = "com.example.fakeloc";
    private static XSharedPreferences prefs;

    private static synchronized XSharedPreferences prefs() {
        if (prefs == null) {
            prefs = new XSharedPreferences(SELF, "settings");
            prefs.makeWorldReadable();
        } else {
            prefs.reload();
        }
        return prefs;
    }

    private static boolean enabled() {
        return prefs().getBoolean("enabled", false);
    }

    private static double lat() {
        try { return Double.parseDouble(prefs().getString("lat", "0")); }
        catch (Exception e) { return 0; }
    }

    private static double lng() {
        try { return Double.parseDouble(prefs().getString("lng", "0")); }
        catch (Exception e) { return 0; }
    }

    private static boolean hideNetwork() {
        return prefs().getBoolean("hide_network", true);
    }

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) {
        if (SELF.equals(lpparam.packageName)) return;

        hookLocation();
        hookWifi();
        hookCell();
    }

    private void hookLocation() {
        try {
            XposedHelpers.findAndHookMethod(Location.class, "getLatitude", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    if (enabled()) param.setResult(lat());
                }
            });
            XposedHelpers.findAndHookMethod(Location.class, "getLongitude", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    if (enabled()) param.setResult(lng());
                }
            });
        } catch (Throwable t) {
            XposedBridge.log("FakeLoc location hook failed: " + t);
        }
    }

    private void hookWifi() {
        try {
            XposedHelpers.findAndHookMethod(WifiManager.class, "getScanResults", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    if (enabled() && hideNetwork()) param.setResult(new ArrayList<>());
                }
            });
        } catch (Throwable t) {
            XposedBridge.log("FakeLoc wifi scan hook failed: " + t);
        }
        try {
            XposedHelpers.findAndHookMethod(WifiInfo.class, "getBSSID", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    if (enabled() && hideNetwork()) param.setResult("02:00:00:00:00:00");
                }
            });
            XposedHelpers.findAndHookMethod(WifiInfo.class, "getSSID", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    if (enabled() && hideNetwork()) param.setResult("<unknown ssid>");
                }
            });
        } catch (Throwable t) {
            XposedBridge.log("FakeLoc wifi info hook failed: " + t);
        }
    }

    private void hookCell() {
        try {
            XposedHelpers.findAndHookMethod(TelephonyManager.class, "getAllCellInfo", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    if (enabled() && hideNetwork()) param.setResult(new ArrayList<>());
                }
            });
        } catch (Throwable t) {
            XposedBridge.log("FakeLoc cell info hook failed: " + t);
        }
        try {
            XposedHelpers.findAndHookMethod(TelephonyManager.class, "getCellLocation",
                    new XC_MethodReplacement() {
                        @Override
                        protected Object replaceHookedMethod(MethodHookParam param) throws Throwable {
                            if (enabled() && hideNetwork()) return null;
                            return XposedBridge.invokeOriginalMethod(param.method, param.thisObject, param.args);
                        }
                    });
        } catch (Throwable t) {
            XposedBridge.log("FakeLoc cell location hook failed: " + t);
        }
    }
                                  }
