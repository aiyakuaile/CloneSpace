package com.aiyakuaile.clonespace.engine.core.log;

import android.os.Build;
import android.os.Process;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.aiyakuaile.clonespace.engine.core.device.DeviceProfileManager;
import com.aiyakuaile.clonespace.engine.core.env.BEnvironment;
import com.aiyakuaile.clonespace.engine.entity.AppConfig;
import com.aiyakuaile.clonespace.engine.utils.FileUtils;
import com.aiyakuaile.clonespace.engine.utils.Slog;

/**
 * Per-clone (space + package) log storage in the host-private directory.
 *
 * Three files per clone under {@code clonespace/logs/}:
 * <ul>
 *   <li>{@code <userId>_<package>_crash.log} — appended by the guest
 *       process uncaught-exception handler (see CrashHandler).</li>
 *   <li>{@code <userId>_<package>.log} — last runtime logcat snapshot
 *       captured by the host log viewer while the clone was running,
 *       plus process-start markers written by the guest.</li>
 *   <li>{@code <userId>_<package>.pids} — pid registry: guest processes
 *       append "pid processName" on start so the host viewer can filter
 *       logcat by pid (guest processes share the host UID, so the host
 *       may read their logcat). Stale entries are pruned by checking
 *       /proc.</li>
 * </ul>
 * Logs never leave the device unless the user explicitly shares them
 * from the log viewer.
 */
public class CloneLog {
    private static final String TAG = "CloneLog";
    private static final long MAX_FILE_BYTES = 512 * 1024;
    private static final Object LOCK = new Object();

    private CloneLog() {
    }

    // ---- file locations -------------------------------------------------

    public static File getCrashLogFile(int userId, String packageName) {
        return new File(BEnvironment.getLogsDir(), userId + "_" + packageName + "_crash.log");
    }

    public static File getRuntimeLogFile(int userId, String packageName) {
        return new File(BEnvironment.getLogsDir(), userId + "_" + packageName + ".log");
    }

    public static File getPidFile(int userId, String packageName) {
        return new File(BEnvironment.getLogsDir(), userId + "_" + packageName + ".pids");
    }

    // ---- guest side -----------------------------------------------------

    /** Called from BActivityThread.initProcess, earliest guest point. */
    public static void onProcessStart(AppConfig config) {
        if (config == null || config.packageName == null) {
            return;
        }
        try {
            registerPid(config.userId, config.packageName, Process.myPid(), config.processName);
            appendLine(getRuntimeLogFile(config.userId, config.packageName),
                    "---- process start " + timestamp()
                            + " pid=" + Process.myPid()
                            + " process=" + config.processName
                            + " package=" + config.packageName
                            + " space=" + (config.userId + 1) + " ----");
        } catch (Throwable e) {
            Slog.w(TAG, "onProcessStart failed", e);
        }
    }

    public static void appendCrash(int userId, String packageName, String processName,
                                   String appVersion, Thread thread, Throwable error) {
        try {
            StringWriter sw = new StringWriter();
            PrintWriter pw = new PrintWriter(sw);
            pw.println("==== CRASH " + timestamp() + " ====");
            pw.println("package: " + packageName);
            pw.println("space: " + (userId + 1) + " (userId=" + userId + ")");
            pw.println("process: " + processName + " pid=" + Process.myPid());
            pw.println("thread: " + (thread == null ? "?" : thread.getName()));
            if (appVersion != null) {
                pw.println("app version: " + appVersion);
            }
            try {
                pw.println("device profile: " + DeviceProfileManager.getOrCreate(userId).displayModel()
                        + " / Android " + Build.VERSION.RELEASE);
            } catch (Throwable ignored) {
            }
            if (error != null) {
                error.printStackTrace(pw);
            }
            pw.println();
            pw.flush();
            appendText(getCrashLogFile(userId, packageName), sw.toString());
            appendLine(getRuntimeLogFile(userId, packageName),
                    "---- crash " + timestamp() + " pid=" + Process.myPid()
                            + " " + (error == null ? "" : error.toString()) + " ----");
        } catch (Throwable e) {
            Slog.w(TAG, "appendCrash failed", e);
        }
    }

    private static void registerPid(int userId, String packageName, int pid, String processName) {
        synchronized (LOCK) {
            Map<Integer, String> entries = readPidEntries(userId, packageName);
            entries.put(pid, processName == null ? packageName : processName);
            // Prune dead pids so the file does not grow forever.
            entries.keySet().removeIf(p -> p != pid && !isAlive(p));
            writePidEntries(userId, packageName, entries);
        }
    }

    // ---- host side ------------------------------------------------------

    /** Live pids of this clone's guest processes (prunes stale entries). */
    public static List<Integer> getLivePids(int userId, String packageName) {
        synchronized (LOCK) {
            Map<Integer, String> entries = readPidEntries(userId, packageName);
            List<Integer> live = new ArrayList<>();
            for (Integer pid : entries.keySet()) {
                if (isAlive(pid)) {
                    live.add(pid);
                }
            }
            if (live.size() != entries.size()) {
                entries.keySet().retainAll(live);
                writePidEntries(userId, packageName, entries);
            }
            return live;
        }
    }

    private static boolean isAlive(int pid) {
        // Guest processes share the host UID, so /proc/<pid> is readable.
        return pid > 0 && new File("/proc/" + pid).exists();
    }

    public static String readFile(File file) {
        if (file == null || !file.exists()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                new FileInputStream(file), StandardCharsets.UTF_8))) {
            char[] buf = new char[8192];
            int n;
            while ((n = reader.read(buf)) > 0) {
                sb.append(buf, 0, n);
            }
        } catch (IOException e) {
            Slog.w(TAG, "readFile failed: " + file, e);
        }
        return sb.toString();
    }

    /** Persist a runtime logcat snapshot (replaces previous snapshot body). */
    public static void saveRuntimeSnapshot(int userId, String packageName, String content) {
        synchronized (LOCK) {
            File file = getRuntimeLogFile(userId, packageName);
            FileUtils.mkdirs(file.getParentFile());
            String text = content == null ? "" : content;
            if (text.length() > MAX_FILE_BYTES) {
                text = text.substring(text.length() - (int) MAX_FILE_BYTES);
            }
            try (FileOutputStream out = new FileOutputStream(file, false)) {
                out.write(text.getBytes(StandardCharsets.UTF_8));
            } catch (IOException e) {
                Slog.w(TAG, "saveRuntimeSnapshot failed", e);
            }
        }
    }

    public static void clearLogs(int userId, String packageName) {
        synchronized (LOCK) {
            deleteQuietly(getCrashLogFile(userId, packageName));
            deleteQuietly(getRuntimeLogFile(userId, packageName));
        }
    }

    /** Uninstall: remove every log file of this clone. */
    public static void deleteLogs(int userId, String packageName) {
        synchronized (LOCK) {
            deleteQuietly(getCrashLogFile(userId, packageName));
            deleteQuietly(getRuntimeLogFile(userId, packageName));
            deleteQuietly(getPidFile(userId, packageName));
        }
    }

    // ---- internals ------------------------------------------------------

    private static Map<Integer, String> readPidEntries(int userId, String packageName) {
        Map<Integer, String> entries = new LinkedHashMap<>();
        String content = readFile(getPidFile(userId, packageName));
        for (String line : content.split("\n")) {
            String[] parts = line.trim().split("\\s+", 2);
            if (parts.length == 0 || parts[0].isEmpty()) {
                continue;
            }
            try {
                entries.put(Integer.parseInt(parts[0]), parts.length > 1 ? parts[1] : packageName);
            } catch (NumberFormatException ignored) {
            }
        }
        return entries;
    }

    private static void writePidEntries(int userId, String packageName, Map<Integer, String> entries) {
        File file = getPidFile(userId, packageName);
        FileUtils.mkdirs(file.getParentFile());
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<Integer, String> e : entries.entrySet()) {
            sb.append(e.getKey()).append(' ').append(e.getValue()).append('\n');
        }
        try (FileOutputStream out = new FileOutputStream(file, false)) {
            out.write(sb.toString().getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            Slog.w(TAG, "writePidEntries failed", e);
        }
    }

    private static void appendLine(File file, String line) {
        appendText(file, line + "\n");
    }

    private static void appendText(File file, String text) {
        synchronized (LOCK) {
            FileUtils.mkdirs(file.getParentFile());
            rotateIfNeeded(file);
            try (FileOutputStream out = new FileOutputStream(file, true)) {
                out.write(text.getBytes(StandardCharsets.UTF_8));
            } catch (IOException e) {
                Slog.w(TAG, "appendText failed: " + file, e);
            }
        }
    }

    /** Keep the newest half when the file grows past the cap. */
    private static void rotateIfNeeded(File file) {
        if (!file.exists() || file.length() < MAX_FILE_BYTES) {
            return;
        }
        String content = readFile(file);
        int keepFrom = content.length() / 2;
        int newline = content.indexOf('\n', keepFrom);
        if (newline >= 0) {
            keepFrom = newline + 1;
        }
        try (FileOutputStream out = new FileOutputStream(file, false)) {
            out.write(content.substring(keepFrom).getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            Slog.w(TAG, "rotate failed: " + file, e);
        }
    }

    private static void deleteQuietly(File file) {
        if (file != null && file.exists() && !file.delete()) {
            Slog.w(TAG, "Failed to delete " + file);
        }
    }

    private static String timestamp() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US).format(new Date());
    }
}
