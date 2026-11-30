package com.minimal.screenoff;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.Manifest;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.content.Context;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ServiceInfo;
import android.content.res.XmlResourceParser;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.xmlpull.v1.XmlPullParser;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {34})
public class ManifestAndPrivacyPolicyTest {

    @Test
    public void manifestContainsOnlyWakeLockAndExcludesForbiddenPermissions() throws Exception {
        Context context = RuntimeEnvironment.getApplication();
        PackageManager pm = context.getPackageManager();
        PackageInfo info = pm.getPackageInfo(
                context.getPackageName(),
                PackageManager.GET_PERMISSIONS | PackageManager.GET_SERVICES | PackageManager.GET_ACTIVITIES
        );

        Set<String> requested = new HashSet<>();
        if (info.requestedPermissions != null) {
            requested.addAll(Arrays.asList(info.requestedPermissions));
        }

        assertEquals(1, requested.size());
        assertTrue(requested.contains(Manifest.permission.WAKE_LOCK));

        assertFalse(requested.contains(Manifest.permission.SYSTEM_ALERT_WINDOW));
        assertFalse(requested.contains(Manifest.permission.INTERNET));
        assertFalse(requested.contains(Manifest.permission.BIND_DEVICE_ADMIN));
        assertFalse(requested.contains(Manifest.permission.QUERY_ALL_PACKAGES));
        assertFalse(requested.contains(Manifest.permission.READ_EXTERNAL_STORAGE));
        assertFalse(requested.contains(Manifest.permission.WRITE_EXTERNAL_STORAGE));
        assertFalse(requested.contains(Manifest.permission.RECEIVE_BOOT_COMPLETED));

        assertEquals(0, info.applicationInfo.flags & ApplicationInfo.FLAG_ALLOW_BACKUP);
    }

    @Test
    public void darkScreenActivityIsRegisteredNotExportedAndSingleTask() throws Exception {
        Context context = RuntimeEnvironment.getApplication();
        PackageManager pm = context.getPackageManager();
        PackageInfo info = pm.getPackageInfo(
                context.getPackageName(),
                PackageManager.GET_ACTIVITIES
        );

        assertNotNull(info.activities);
        ActivityInfo darkScreen = null;
        for (ActivityInfo act : info.activities) {
            if (act.name.endsWith("DarkScreenActivity")) {
                darkScreen = act;
            }
        }
        assertNotNull(darkScreen);
        assertFalse(darkScreen.exported);
        assertEquals(ActivityInfo.LAUNCH_SINGLE_TASK, darkScreen.launchMode);
    }

    @Test
    public void servicesAreProtectedAndAccessibilityCannotInspectPaymentOrOtherApps() throws Exception {
        Context context = RuntimeEnvironment.getApplication();
        PackageManager pm = context.getPackageManager();
        PackageInfo info = pm.getPackageInfo(context.getPackageName(), PackageManager.GET_SERVICES);

        assertNotNull(info.services);
        ServiceInfo tileService = null;
        ServiceInfo accService = null;
        for (ServiceInfo svc : info.services) {
            if (svc.name.endsWith("BlackoutTileService")) {
                tileService = svc;
            } else if (svc.name.endsWith("ScreenOffAccessibilityService")) {
                accService = svc;
            }
        }

        assertNotNull(tileService);
        assertEquals(Manifest.permission.BIND_QUICK_SETTINGS_TILE, tileService.permission);

        assertNotNull(accService);
        assertEquals(Manifest.permission.BIND_ACCESSIBILITY_SERVICE, accService.permission);

        try (XmlResourceParser parser = context.getResources()
                .getXml(R.xml.accessibility_service_config)) {
            int eventType = parser.getEventType();
            boolean foundTag = false;
            while (eventType != XmlPullParser.END_DOCUMENT) {
                if (eventType == XmlPullParser.START_TAG
                        && "accessibility-service".equals(parser.getName())) {
                    foundTag = true;
                    String canRetrieve = parser.getAttributeValue(
                            "http://schemas.android.com/apk/res/android",
                            "canRetrieveWindowContent"
                    );
                    String eventTypes = parser.getAttributeValue(
                            "http://schemas.android.com/apk/res/android",
                            "accessibilityEventTypes"
                    );
                    String packageNames = parser.getAttributeValue(
                            "http://schemas.android.com/apk/res/android",
                            "packageNames"
                    );
                    String canPerformGestures = parser.getAttributeValue(
                            "http://schemas.android.com/apk/res/android",
                            "canPerformGestures"
                    );
                    assertEquals("false", canRetrieve);
                    assertEquals(null, eventTypes);
                    assertEquals(null, packageNames);
                    assertEquals(null, canPerformGestures);
                }
                eventType = parser.next();
            }
            assertTrue(foundTag);
        }
        assertEquals(0, AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS
                & AccessibilityServiceInfo.DEFAULT);
    }
}
