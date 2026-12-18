// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.commons.lang3;

import java.nio.file.Paths;
import java.nio.file.Path;
import java.io.File;

public class SystemUtils
{
    private static final String OS_NAME_WINDOWS_PREFIX = "Windows";
    public static final String FILE_ENCODING;
    @Deprecated
    public static final String FILE_SEPARATOR;
    @Deprecated
    public static final String JAVA_AWT_FONTS;
    @Deprecated
    public static final String JAVA_AWT_GRAPHICSENV;
    @Deprecated
    public static final String JAVA_AWT_HEADLESS;
    @Deprecated
    public static final String JAVA_AWT_PRINTERJOB;
    public static final String JAVA_CLASS_PATH;
    public static final String JAVA_CLASS_VERSION;
    @Deprecated
    public static final String JAVA_COMPILER;
    @Deprecated
    public static final String JAVA_ENDORSED_DIRS;
    @Deprecated
    public static final String JAVA_EXT_DIRS;
    public static final String JAVA_HOME;
    public static final String JAVA_IO_TMPDIR;
    public static final String JAVA_LIBRARY_PATH;
    public static final String JAVA_RUNTIME_NAME;
    public static final String JAVA_RUNTIME_VERSION;
    public static final String JAVA_SPECIFICATION_NAME;
    public static final String JAVA_SPECIFICATION_VENDOR;
    public static final String JAVA_SPECIFICATION_VERSION;
    private static final JavaVersion JAVA_SPECIFICATION_VERSION_AS_ENUM;
    public static final String JAVA_UTIL_PREFS_PREFERENCES_FACTORY;
    public static final String JAVA_VENDOR;
    public static final String JAVA_VENDOR_URL;
    public static final String JAVA_VERSION;
    public static final String JAVA_VM_INFO;
    public static final String JAVA_VM_NAME;
    public static final String JAVA_VM_SPECIFICATION_NAME;
    public static final String JAVA_VM_SPECIFICATION_VENDOR;
    public static final String JAVA_VM_SPECIFICATION_VERSION;
    public static final String JAVA_VM_VENDOR;
    public static final String JAVA_VM_VERSION;
    @Deprecated
    public static final String LINE_SEPARATOR;
    public static final String OS_ARCH;
    public static final String OS_NAME;
    public static final String OS_VERSION;
    @Deprecated
    public static final String PATH_SEPARATOR;
    public static final String USER_COUNTRY;
    public static final String USER_DIR;
    public static final String USER_HOME;
    public static final String USER_LANGUAGE;
    public static final String USER_NAME;
    public static final String USER_TIMEZONE;
    public static final boolean IS_JAVA_1_1;
    public static final boolean IS_JAVA_1_2;
    public static final boolean IS_JAVA_1_3;
    public static final boolean IS_JAVA_1_4;
    public static final boolean IS_JAVA_1_5;
    public static final boolean IS_JAVA_1_6;
    public static final boolean IS_JAVA_1_7;
    public static final boolean IS_JAVA_1_8;
    @Deprecated
    public static final boolean IS_JAVA_1_9;
    public static final boolean IS_JAVA_9;
    public static final boolean IS_JAVA_10;
    public static final boolean IS_JAVA_11;
    public static final boolean IS_JAVA_12;
    public static final boolean IS_JAVA_13;
    public static final boolean IS_JAVA_14;
    public static final boolean IS_JAVA_15;
    public static final boolean IS_JAVA_16;
    public static final boolean IS_JAVA_17;
    public static final boolean IS_JAVA_18;
    public static final boolean IS_JAVA_19;
    public static final boolean IS_JAVA_20;
    public static final boolean IS_JAVA_21;
    public static final boolean IS_JAVA_22;
    public static final boolean IS_JAVA_23;
    public static final boolean IS_JAVA_24;
    public static final boolean IS_OS_AIX;
    public static final boolean IS_OS_ANDROID;
    public static final boolean IS_OS_HP_UX;
    public static final boolean IS_OS_400;
    public static final boolean IS_OS_IRIX;
    public static final boolean IS_OS_LINUX;
    public static final boolean IS_OS_MAC;
    public static final boolean IS_OS_MAC_OSX;
    public static final boolean IS_OS_MAC_OSX_CHEETAH;
    public static final boolean IS_OS_MAC_OSX_PUMA;
    public static final boolean IS_OS_MAC_OSX_JAGUAR;
    public static final boolean IS_OS_MAC_OSX_PANTHER;
    public static final boolean IS_OS_MAC_OSX_TIGER;
    public static final boolean IS_OS_MAC_OSX_LEOPARD;
    public static final boolean IS_OS_MAC_OSX_SNOW_LEOPARD;
    public static final boolean IS_OS_MAC_OSX_LION;
    public static final boolean IS_OS_MAC_OSX_MOUNTAIN_LION;
    public static final boolean IS_OS_MAC_OSX_MAVERICKS;
    public static final boolean IS_OS_MAC_OSX_YOSEMITE;
    public static final boolean IS_OS_MAC_OSX_EL_CAPITAN;
    public static final boolean IS_OS_MAC_OSX_SIERRA;
    public static final boolean IS_OS_MAC_OSX_HIGH_SIERRA;
    public static final boolean IS_OS_MAC_OSX_MOJAVE;
    public static final boolean IS_OS_MAC_OSX_CATALINA;
    public static final boolean IS_OS_MAC_OSX_BIG_SUR;
    public static final boolean IS_OS_MAC_OSX_MONTEREY;
    public static final boolean IS_OS_MAC_OSX_VENTURA;
    public static final boolean IS_OS_MAC_OSX_SONOMA;
    public static final boolean IS_OS_MAC_OSX_SEQUOIA;
    public static final boolean IS_OS_FREE_BSD;
    public static final boolean IS_OS_OPEN_BSD;
    public static final boolean IS_OS_NET_BSD;
    public static final boolean IS_OS_NETWARE;
    public static final boolean IS_OS_OS2;
    public static final boolean IS_OS_SOLARIS;
    public static final boolean IS_OS_SUN_OS;
    public static final boolean IS_OS_UNIX;
    public static final boolean IS_OS_WINDOWS;
    public static final boolean IS_OS_WINDOWS_2000;
    public static final boolean IS_OS_WINDOWS_2003;
    public static final boolean IS_OS_WINDOWS_2008;
    public static final boolean IS_OS_WINDOWS_2012;
    public static final boolean IS_OS_WINDOWS_95;
    public static final boolean IS_OS_WINDOWS_98;
    public static final boolean IS_OS_WINDOWS_ME;
    public static final boolean IS_OS_WINDOWS_NT;
    public static final boolean IS_OS_WINDOWS_XP;
    public static final boolean IS_OS_WINDOWS_VISTA;
    public static final boolean IS_OS_WINDOWS_7;
    public static final boolean IS_OS_WINDOWS_8;
    public static final boolean IS_OS_WINDOWS_10;
    public static final boolean IS_OS_WINDOWS_11;
    public static final boolean IS_OS_ZOS;
    public static final String USER_HOME_KEY = "user.home";
    @Deprecated
    public static final String USER_NAME_KEY = "user.name";
    @Deprecated
    public static final String USER_DIR_KEY = "user.dir";
    @Deprecated
    public static final String JAVA_IO_TMPDIR_KEY = "java.io.tmpdir";
    @Deprecated
    public static final String JAVA_HOME_KEY = "java.home";
    @Deprecated
    public static final String AWT_TOOLKIT;
    
    public static String getEnvironmentVariable(final String name, final String defaultValue) {
        try {
            final String value = System.getenv(name);
            return (value == null) ? defaultValue : value;
        }
        catch (final SecurityException ex) {
            return defaultValue;
        }
    }
    
    public static String getHostName() {
        return SystemUtils.IS_OS_WINDOWS ? System.getenv("COMPUTERNAME") : System.getenv("HOSTNAME");
    }
    
    public static File getJavaHome() {
        return new File(SystemProperties.getJavaHome());
    }
    
    public static Path getJavaHomePath() {
        return Paths.get(SystemProperties.getJavaHome(), new String[0]);
    }
    
    public static File getJavaIoTmpDir() {
        return new File(SystemProperties.getJavaIoTmpdir());
    }
    
    public static Path getJavaIoTmpDirPath() {
        return Paths.get(SystemProperties.getJavaIoTmpdir(), new String[0]);
    }
    
    private static boolean getJavaVersionMatches(final String versionPrefix) {
        return isJavaVersionMatch(SystemUtils.JAVA_SPECIFICATION_VERSION, versionPrefix);
    }
    
    private static boolean getOsMatches(final String osNamePrefix, final String osVersionPrefix) {
        return isOsMatch(SystemUtils.OS_NAME, SystemUtils.OS_VERSION, osNamePrefix, osVersionPrefix);
    }
    
    private static boolean getOsNameMatches(final String osNamePrefix) {
        return isOsNameMatch(SystemUtils.OS_NAME, osNamePrefix);
    }
    
    public static File getUserDir() {
        return new File(SystemProperties.getUserDir());
    }
    
    public static Path getUserDirPath() {
        return Paths.get(SystemProperties.getUserDir(), new String[0]);
    }
    
    public static File getUserHome() {
        return new File(SystemProperties.getUserHome());
    }
    
    public static Path getUserHomePath() {
        return Paths.get(SystemProperties.getUserHome(), new String[0]);
    }
    
    @Deprecated
    public static String getUserName() {
        return SystemProperties.getUserName();
    }
    
    @Deprecated
    public static String getUserName(final String defaultValue) {
        return SystemProperties.getUserName(defaultValue);
    }
    
    @Deprecated
    public static boolean isJavaAwtHeadless() {
        return Boolean.TRUE.toString().equals(SystemUtils.JAVA_AWT_HEADLESS);
    }
    
    public static boolean isJavaVersionAtLeast(final JavaVersion requiredVersion) {
        return SystemUtils.JAVA_SPECIFICATION_VERSION_AS_ENUM != null && SystemUtils.JAVA_SPECIFICATION_VERSION_AS_ENUM.atLeast(requiredVersion);
    }
    
    public static boolean isJavaVersionAtMost(final JavaVersion requiredVersion) {
        return SystemUtils.JAVA_SPECIFICATION_VERSION_AS_ENUM != null && SystemUtils.JAVA_SPECIFICATION_VERSION_AS_ENUM.atMost(requiredVersion);
    }
    
    static boolean isJavaVersionMatch(final String version, final String versionPrefix) {
        return version != null && version.startsWith(versionPrefix);
    }
    
    static boolean isOsMatch(final String osName, final String osVersion, final String osNamePrefix, final String osVersionPrefix) {
        return osName != null && osVersion != null && isOsNameMatch(osName, osNamePrefix) && isOsVersionMatch(osVersion, osVersionPrefix);
    }
    
    static boolean isOsNameMatch(final String osName, final String osNamePrefix) {
        return osName != null && Strings.CI.startsWith(osName, osNamePrefix);
    }
    
    static boolean isOsVersionMatch(final String osVersion, final String osVersionPrefix) {
        if (StringUtils.isEmpty(osVersion)) {
            return false;
        }
        final String[] versionPrefixParts = JavaVersion.split(osVersionPrefix);
        final String[] versionParts = JavaVersion.split(osVersion);
        for (int i = 0; i < Math.min(versionPrefixParts.length, versionParts.length); ++i) {
            if (!versionPrefixParts[i].equals(versionParts[i])) {
                return false;
            }
        }
        return true;
    }
    
    static {
        FILE_ENCODING = SystemProperties.getFileEncoding();
        FILE_SEPARATOR = SystemProperties.getFileSeparator();
        JAVA_AWT_FONTS = SystemProperties.getJavaAwtFonts();
        JAVA_AWT_GRAPHICSENV = SystemProperties.getJavaAwtGraphicsenv();
        JAVA_AWT_HEADLESS = SystemProperties.getJavaAwtHeadless();
        JAVA_AWT_PRINTERJOB = SystemProperties.getJavaAwtPrinterjob();
        JAVA_CLASS_PATH = SystemProperties.getJavaClassPath();
        JAVA_CLASS_VERSION = SystemProperties.getJavaClassVersion();
        JAVA_COMPILER = SystemProperties.getJavaCompiler();
        JAVA_ENDORSED_DIRS = SystemProperties.getJavaEndorsedDirs();
        JAVA_EXT_DIRS = SystemProperties.getJavaExtDirs();
        JAVA_HOME = SystemProperties.getJavaHome();
        JAVA_IO_TMPDIR = SystemProperties.getJavaIoTmpdir();
        JAVA_LIBRARY_PATH = SystemProperties.getJavaLibraryPath();
        JAVA_RUNTIME_NAME = SystemProperties.getJavaRuntimeName();
        JAVA_RUNTIME_VERSION = SystemProperties.getJavaRuntimeVersion();
        JAVA_SPECIFICATION_NAME = SystemProperties.getJavaSpecificationName();
        JAVA_SPECIFICATION_VENDOR = SystemProperties.getJavaSpecificationVendor();
        JAVA_SPECIFICATION_VERSION = SystemProperties.getJavaSpecificationVersion();
        JAVA_SPECIFICATION_VERSION_AS_ENUM = JavaVersion.get(SystemUtils.JAVA_SPECIFICATION_VERSION);
        JAVA_UTIL_PREFS_PREFERENCES_FACTORY = SystemProperties.getJavaUtilPrefsPreferencesFactory();
        JAVA_VENDOR = SystemProperties.getJavaVendor();
        JAVA_VENDOR_URL = SystemProperties.getJavaVendorUrl();
        JAVA_VERSION = SystemProperties.getJavaVersion();
        JAVA_VM_INFO = SystemProperties.getJavaVmInfo();
        JAVA_VM_NAME = SystemProperties.getJavaVmName();
        JAVA_VM_SPECIFICATION_NAME = SystemProperties.getJavaVmSpecificationName();
        JAVA_VM_SPECIFICATION_VENDOR = SystemProperties.getJavaVmSpecificationVendor();
        JAVA_VM_SPECIFICATION_VERSION = SystemProperties.getJavaVmSpecificationVersion();
        JAVA_VM_VENDOR = SystemProperties.getJavaVmVendor();
        JAVA_VM_VERSION = SystemProperties.getJavaVmVersion();
        LINE_SEPARATOR = SystemProperties.getLineSeparator();
        OS_ARCH = SystemProperties.getOsArch();
        OS_NAME = SystemProperties.getOsName();
        OS_VERSION = SystemProperties.getOsVersion();
        PATH_SEPARATOR = SystemProperties.getPathSeparator();
        USER_COUNTRY = SystemProperties.getProperty("user.country", () -> SystemProperties.getProperty("user.region"));
        USER_DIR = SystemProperties.getUserDir();
        USER_HOME = SystemProperties.getUserHome();
        USER_LANGUAGE = SystemProperties.getUserLanguage();
        USER_NAME = SystemProperties.getUserName();
        USER_TIMEZONE = SystemProperties.getUserTimezone();
        IS_JAVA_1_1 = getJavaVersionMatches("1.1");
        IS_JAVA_1_2 = getJavaVersionMatches("1.2");
        IS_JAVA_1_3 = getJavaVersionMatches("1.3");
        IS_JAVA_1_4 = getJavaVersionMatches("1.4");
        IS_JAVA_1_5 = getJavaVersionMatches("1.5");
        IS_JAVA_1_6 = getJavaVersionMatches("1.6");
        IS_JAVA_1_7 = getJavaVersionMatches("1.7");
        IS_JAVA_1_8 = getJavaVersionMatches("1.8");
        IS_JAVA_1_9 = getJavaVersionMatches("9");
        IS_JAVA_9 = getJavaVersionMatches("9");
        IS_JAVA_10 = getJavaVersionMatches("10");
        IS_JAVA_11 = getJavaVersionMatches("11");
        IS_JAVA_12 = getJavaVersionMatches("12");
        IS_JAVA_13 = getJavaVersionMatches("13");
        IS_JAVA_14 = getJavaVersionMatches("14");
        IS_JAVA_15 = getJavaVersionMatches("15");
        IS_JAVA_16 = getJavaVersionMatches("16");
        IS_JAVA_17 = getJavaVersionMatches("17");
        IS_JAVA_18 = getJavaVersionMatches("18");
        IS_JAVA_19 = getJavaVersionMatches("19");
        IS_JAVA_20 = getJavaVersionMatches("20");
        IS_JAVA_21 = getJavaVersionMatches("21");
        IS_JAVA_22 = getJavaVersionMatches("22");
        IS_JAVA_23 = getJavaVersionMatches("23");
        IS_JAVA_24 = getJavaVersionMatches("24");
        IS_OS_AIX = getOsNameMatches("AIX");
        IS_OS_ANDROID = Strings.CS.contains(SystemProperties.getJavaVendor(), "Android");
        IS_OS_HP_UX = getOsNameMatches("HP-UX");
        IS_OS_400 = getOsNameMatches("OS/400");
        IS_OS_IRIX = getOsNameMatches("Irix");
        IS_OS_LINUX = getOsNameMatches("Linux");
        IS_OS_MAC = getOsNameMatches("Mac");
        IS_OS_MAC_OSX = getOsNameMatches("Mac OS X");
        IS_OS_MAC_OSX_CHEETAH = getOsMatches("Mac OS X", "10.0");
        IS_OS_MAC_OSX_PUMA = getOsMatches("Mac OS X", "10.1");
        IS_OS_MAC_OSX_JAGUAR = getOsMatches("Mac OS X", "10.2");
        IS_OS_MAC_OSX_PANTHER = getOsMatches("Mac OS X", "10.3");
        IS_OS_MAC_OSX_TIGER = getOsMatches("Mac OS X", "10.4");
        IS_OS_MAC_OSX_LEOPARD = getOsMatches("Mac OS X", "10.5");
        IS_OS_MAC_OSX_SNOW_LEOPARD = getOsMatches("Mac OS X", "10.6");
        IS_OS_MAC_OSX_LION = getOsMatches("Mac OS X", "10.7");
        IS_OS_MAC_OSX_MOUNTAIN_LION = getOsMatches("Mac OS X", "10.8");
        IS_OS_MAC_OSX_MAVERICKS = getOsMatches("Mac OS X", "10.9");
        IS_OS_MAC_OSX_YOSEMITE = getOsMatches("Mac OS X", "10.10");
        IS_OS_MAC_OSX_EL_CAPITAN = getOsMatches("Mac OS X", "10.11");
        IS_OS_MAC_OSX_SIERRA = getOsMatches("Mac OS X", "10.12");
        IS_OS_MAC_OSX_HIGH_SIERRA = getOsMatches("Mac OS X", "10.13");
        IS_OS_MAC_OSX_MOJAVE = getOsMatches("Mac OS X", "10.14");
        IS_OS_MAC_OSX_CATALINA = getOsMatches("Mac OS X", "10.15");
        IS_OS_MAC_OSX_BIG_SUR = getOsMatches("Mac OS X", "11");
        IS_OS_MAC_OSX_MONTEREY = getOsMatches("Mac OS X", "12");
        IS_OS_MAC_OSX_VENTURA = getOsMatches("Mac OS X", "13");
        IS_OS_MAC_OSX_SONOMA = getOsMatches("Mac OS X", "14");
        IS_OS_MAC_OSX_SEQUOIA = getOsMatches("Mac OS X", "15");
        IS_OS_FREE_BSD = getOsNameMatches("FreeBSD");
        IS_OS_OPEN_BSD = getOsNameMatches("OpenBSD");
        IS_OS_NET_BSD = getOsNameMatches("NetBSD");
        IS_OS_NETWARE = getOsNameMatches("Netware");
        IS_OS_OS2 = getOsNameMatches("OS/2");
        IS_OS_SOLARIS = getOsNameMatches("Solaris");
        IS_OS_SUN_OS = getOsNameMatches("SunOS");
        IS_OS_UNIX = (SystemUtils.IS_OS_AIX || SystemUtils.IS_OS_HP_UX || SystemUtils.IS_OS_IRIX || SystemUtils.IS_OS_LINUX || SystemUtils.IS_OS_MAC_OSX || SystemUtils.IS_OS_SOLARIS || SystemUtils.IS_OS_SUN_OS || SystemUtils.IS_OS_FREE_BSD || SystemUtils.IS_OS_OPEN_BSD || SystemUtils.IS_OS_NET_BSD);
        IS_OS_WINDOWS = getOsNameMatches("Windows");
        IS_OS_WINDOWS_2000 = getOsNameMatches("Windows 2000");
        IS_OS_WINDOWS_2003 = getOsNameMatches("Windows 2003");
        IS_OS_WINDOWS_2008 = getOsNameMatches("Windows Server 2008");
        IS_OS_WINDOWS_2012 = getOsNameMatches("Windows Server 2012");
        IS_OS_WINDOWS_95 = getOsNameMatches("Windows 95");
        IS_OS_WINDOWS_98 = getOsNameMatches("Windows 98");
        IS_OS_WINDOWS_ME = getOsNameMatches("Windows Me");
        IS_OS_WINDOWS_NT = getOsNameMatches("Windows NT");
        IS_OS_WINDOWS_XP = getOsNameMatches("Windows XP");
        IS_OS_WINDOWS_VISTA = getOsNameMatches("Windows Vista");
        IS_OS_WINDOWS_7 = getOsNameMatches("Windows 7");
        IS_OS_WINDOWS_8 = getOsNameMatches("Windows 8");
        IS_OS_WINDOWS_10 = getOsNameMatches("Windows 10");
        IS_OS_WINDOWS_11 = getOsNameMatches("Windows 11");
        IS_OS_ZOS = getOsNameMatches("z/OS");
        AWT_TOOLKIT = SystemProperties.getAwtToolkit();
    }
}
