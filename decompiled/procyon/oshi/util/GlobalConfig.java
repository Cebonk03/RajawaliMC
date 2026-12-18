// 
// Decompiled by Procyon v0.6.0
// 

package oshi.util;

import java.util.Map;
import java.util.Properties;
import oshi.annotation.concurrent.NotThreadSafe;

@NotThreadSafe
public final class GlobalConfig
{
    private static final String OSHI_PROPERTIES = "oshi.properties";
    private static final Properties CONFIG;
    public static final String OSHI_UTIL_MEMOIZER_EXPIRATION = "oshi.util.memoizer.expiration";
    public static final String OSHI_UTIL_WMI_TIMEOUT = "oshi.util.wmi.timeout";
    public static final String OSHI_UTIL_PROC_PATH = "oshi.util.proc.path";
    public static final String OSHI_UTIL_SYS_PATH = "oshi.util.sys.path";
    public static final String OSHI_UTIL_DEV_PATH = "oshi.util.dev.path";
    public static final String OSHI_PSEUDO_FILESYSTEM_TYPES = "oshi.pseudo.filesystem.types";
    public static final String OSHI_NETWORK_FILESYSTEM_TYPES = "oshi.network.filesystem.types";
    public static final String OSHI_OS_LINUX_ALLOWUDEV = "oshi.os.linux.allowudev";
    public static final String OSHI_OS_LINUX_PROCFS_LOGWARNING = "oshi.os.linux.procfs.logwarning";
    public static final String OSHI_OS_MAC_SYSCTL_LOGWARNING = "oshi.os.mac.sysctl.logwarning";
    public static final String OSHI_OS_WINDOWS_EVENTLOG = "oshi.os.windows.eventlog";
    public static final String OSHI_OS_WINDOWS_PROCSTATE_SUSPENDED = "oshi.os.windows.procstate.suspended";
    public static final String OSHI_OS_WINDOWS_COMMANDLINE_BATCH = "oshi.os.windows.commandline.batch";
    public static final String OSHI_OS_WINDOWS_HKEYPERFDATA = "oshi.os.windows.hkeyperfdata";
    public static final String OSHI_OS_WINDOWS_LEGACY_SYSTEM_COUNTERS = "oshi.os.windows.legacy.system.counters";
    public static final String OSHI_OS_WINDOWS_LOADAVERAGE = "oshi.os.windows.loadaverage";
    public static final String OSHI_OS_WINDOWS_CPU_UTILITY = "oshi.os.windows.cpu.utility";
    public static final String OSHI_OS_WINDOWS_PERFDISK_DIABLED = "oshi.os.windows.perfdisk.disabled";
    public static final String OSHI_OS_WINDOWS_PERFOS_DIABLED = "oshi.os.windows.perfos.disabled";
    public static final String OSHI_OS_WINDOWS_PERFPROC_DIABLED = "oshi.os.windows.perfproc.disabled";
    public static final String OSHI_OS_WINDOWS_PERF_DISABLE_ALL_ON_FAILURE = "oshi.os.windows.perf.disable.all.on.failure";
    public static final String OSHI_OS_UNIX_WHOCOMMAND = "oshi.os.unix.whoCommand";
    public static final String OSHI_OS_SOLARIS_ALLOWKSTAT2 = "oshi.os.solaris.allowKstat2";
    
    private GlobalConfig() {
    }
    
    public static String get(final String key) {
        return GlobalConfig.CONFIG.getProperty(key);
    }
    
    public static String get(final String key, final String def) {
        return GlobalConfig.CONFIG.getProperty(key, def);
    }
    
    public static int get(final String key, final int def) {
        final String value = GlobalConfig.CONFIG.getProperty(key);
        return (value == null) ? def : ParseUtil.parseIntOrDefault(value, def);
    }
    
    public static double get(final String key, final double def) {
        final String value = GlobalConfig.CONFIG.getProperty(key);
        return (value == null) ? def : ParseUtil.parseDoubleOrDefault(value, def);
    }
    
    public static boolean get(final String key, final boolean def) {
        final String value = GlobalConfig.CONFIG.getProperty(key);
        return (value == null) ? def : Boolean.parseBoolean(value);
    }
    
    public static void set(final String key, final Object val) {
        if (val == null) {
            GlobalConfig.CONFIG.remove(key);
        }
        else {
            GlobalConfig.CONFIG.setProperty(key, val.toString());
        }
    }
    
    public static void remove(final String key) {
        GlobalConfig.CONFIG.remove(key);
    }
    
    public static void clear() {
        GlobalConfig.CONFIG.clear();
    }
    
    public static void load(final Properties properties) {
        GlobalConfig.CONFIG.putAll(properties);
    }
    
    static {
        CONFIG = FileUtil.readPropertiesFromFilename("oshi.properties");
        System.getProperties().forEach((k, v) -> {
            final String key = k.toString();
            if (key.startsWith("oshi.")) {
                set(key, v);
            }
        });
    }
    
    public static class PropertyException extends RuntimeException
    {
        private static final long serialVersionUID = -7482581936621748005L;
        
        public PropertyException(final String property) {
            super("Invalid property: \"" + property + "\" = " + GlobalConfig.get(property, null));
        }
        
        public PropertyException(final String property, final String message) {
            super("Invalid property \"" + property + "\": " + message);
        }
    }
}
