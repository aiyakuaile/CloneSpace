package com.aiyakuaile.clonespace.engine.core.device;

import android.os.Build;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;

import com.aiyakuaile.clonespace.engine.CloneSpaceCore;
import com.aiyakuaile.clonespace.engine.app.BActivityThread;
import com.aiyakuaile.clonespace.engine.core.NativeCore;
import com.aiyakuaile.clonespace.engine.core.env.BEnvironment;
import com.aiyakuaile.clonespace.engine.utils.Slog;

/**
 * Owns the per-space {@link DeviceProfile}: one profile file per space in
 * the engine system directory, generated on first use (space creation or
 * first guest launch after upgrade), stable across launches, deleted with
 * the space, and applied to guest processes only.
 */
public class DeviceProfileManager {
    private static final String TAG = "DeviceProfileManager";

    private static final Map<Integer, DeviceProfile> CACHE = new ConcurrentHashMap<>();
    private static volatile boolean sAppliedToProcess;

    public static DeviceProfile getOrCreate(int userId) {
        DeviceProfile cached = CACHE.get(userId);
        if (cached != null) {
            return cached;
        }
        synchronized (DeviceProfileManager.class) {
            cached = CACHE.get(userId);
            if (cached != null) {
                return cached;
            }
            DeviceProfile profile = load(userId);
            if (profile != null) {
                // Android version always follows the real system, even for
                // profiles generated before an OS upgrade.
                DeviceProfile.applySystemVersion(profile);
            }
            if (profile == null) {
                profile = DeviceProfile.generate();
                save(userId, profile);
                Slog.d(TAG, "Generated device profile for space " + userId + ": " + profile.displayModel());
            }
            CACHE.put(userId, profile);
            return profile;
        }
    }

    /** Profile of the space this guest process belongs to. */
    public static DeviceProfile current() {
        return getOrCreate(BActivityThread.getUserId());
    }

    public static DeviceProfile regenerate(int userId) {
        synchronized (DeviceProfileManager.class) {
            DeviceProfile profile = DeviceProfile.generate();
            save(userId, profile);
            CACHE.put(userId, profile);
            Slog.d(TAG, "Regenerated device profile for space " + userId + ": " + profile.displayModel());
            return profile;
        }
    }

    /** Regenerate with a user-chosen catalog model (new identifiers). */
    public static DeviceProfile setModel(int userId, int catalogIndex) {
        synchronized (DeviceProfileManager.class) {
            DeviceProfile profile = DeviceProfile.generate(catalogIndex);
            save(userId, profile);
            CACHE.put(userId, profile);
            Slog.d(TAG, "Set device profile model for space " + userId + ": " + profile.displayModel());
            return profile;
        }
    }

    public static void delete(int userId) {
        synchronized (DeviceProfileManager.class) {
            CACHE.remove(userId);
            File file = BEnvironment.getDeviceProfileConf(userId);
            if (file.exists() && !file.delete()) {
                Slog.w(TAG, "Failed to delete device profile for space " + userId);
            }
        }
    }

    private static DeviceProfile load(int userId) {
        File file = BEnvironment.getDeviceProfileConf(userId);
        if (!file.exists()) {
            return null;
        }
        Properties properties = new Properties();
        try (FileInputStream in = new FileInputStream(file)) {
            properties.load(in);
        } catch (IOException e) {
            Slog.w(TAG, "Failed to load device profile for space " + userId, e);
            return null;
        }
        return DeviceProfile.fromProperties(properties);
    }

    private static void save(int userId, DeviceProfile profile) {
        File file = BEnvironment.getDeviceProfileConf(userId);
        File dir = file.getParentFile();
        if (dir != null && !dir.exists()) {
            dir.mkdirs();
        }
        File tmp = new File(dir, file.getName() + ".tmp");
        try (FileOutputStream out = new FileOutputStream(tmp)) {
            profile.toProperties().store(out, "CloneSpace device profile for space " + userId);
        } catch (IOException e) {
            Slog.w(TAG, "Failed to save device profile for space " + userId, e);
            return;
        }
        if (!tmp.renameTo(file)) {
            // rename can fail across filesystems; fall back to direct write
            try (FileOutputStream out = new FileOutputStream(file)) {
                profile.toProperties().store(out, "CloneSpace device profile for space " + userId);
            } catch (IOException e) {
                Slog.w(TAG, "Failed to save device profile for space " + userId, e);
            }
            tmp.delete();
        }
    }

    /**
     * Apply the current space's profile to this guest process: Build.*
     * static fields for Java readers and the native property hook for
     * SystemProperties / __system_property_get readers. Idempotent; must
     * only be called in guest (BAppClient) processes so the host app keeps
     * seeing the real device.
     */
    public static void applyToCurrentProcess() {
        if (sAppliedToProcess) {
            return;
        }
        if (!CloneSpaceCore.get().isBlackProcess()) {
            return;
        }
        synchronized (DeviceProfileManager.class) {
            if (sAppliedToProcess) {
                return;
            }
            DeviceProfile profile = current();
            applyBuildFields(profile);
            applyNativeProperties(profile);
            sAppliedToProcess = true;
            Slog.d(TAG, "Applied device profile " + profile.displayModel()
                    + " to space " + BActivityThread.getUserId());
        }
    }

    private static void applyBuildFields(DeviceProfile profile) {
        setBuildField("BRAND", profile.brand);
        setBuildField("MANUFACTURER", profile.manufacturer);
        setBuildField("MODEL", profile.model);
        setBuildField("DEVICE", profile.device);
        setBuildField("PRODUCT", profile.product);
        setBuildField("BOARD", profile.board);
        setBuildField("HARDWARE", profile.hardware);
        setBuildField("FINGERPRINT", profile.fingerprint);
        setBuildField("ID", profile.buildId);
        setBuildField("DISPLAY", profile.display);
        setBuildField("SERIAL", profile.serial);
        setBuildField("TYPE", "user");
        setBuildField("TAGS", "release-keys");
        try {
            Class<?> versionClass = Class.forName("android.os.Build$VERSION");
            setStaticField(versionClass, "RELEASE", profile.release);
            setStaticField(versionClass, "SDK_INT", profile.sdk);
            setStaticField(versionClass, "SECURITY_PATCH", profile.securityPatch);
        } catch (Throwable e) {
            Slog.w(TAG, "Failed to apply Build.VERSION fields", e);
        }
    }

    private static void setBuildField(String name, String value) {
        if (value == null || value.isEmpty()) {
            return;
        }
        try {
            setStaticField(Build.class, name, value);
        } catch (Throwable e) {
            Slog.w(TAG, "Failed to set Build." + name, e);
        }
    }

    private static void setStaticField(Class<?> clazz, String name, Object value) throws Exception {
        Field field = clazz.getDeclaredField(name);
        field.setAccessible(true);
        try {
            Field modifiers = Field.class.getDeclaredField("modifiers");
            modifiers.setAccessible(true);
            modifiers.setInt(field, field.getModifiers() & ~Modifier.FINAL);
        } catch (Throwable ignored) {
            // ART usually allows setAccessible + set on static finals anyway
        }
        field.set(null, value);
    }

    private static void applyNativeProperties(DeviceProfile profile) {
        try {
            Map<String, String> props = profile.systemProperties();
            String[] keys = props.keySet().toArray(new String[0]);
            String[] values = new String[keys.length];
            for (int i = 0; i < keys.length; i++) {
                values[i] = props.get(keys[i]);
            }
            NativeCore.setSpoofedProperties(keys, values);
        } catch (Throwable e) {
            Slog.w(TAG, "Failed to apply native spoofed properties", e);
        }
    }
}
