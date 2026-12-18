// 
// Decompiled by Procyon v0.6.0
// 

package net.jpountz.util;

import java.io.InputStream;
import java.io.IOException;
import java.io.FileOutputStream;
import java.io.FilenameFilter;
import java.io.File;

public enum Native
{
    private static boolean loaded;
    
    private static String arch() {
        return System.getProperty("os.arch");
    }
    
    private static Native.OS os() {
        final String osName = System.getProperty("os.name");
        if (osName.contains("Linux")) {
            return Native.OS.LINUX;
        }
        if (osName.contains("Mac")) {
            return Native.OS.MAC;
        }
        if (osName.contains("Windows")) {
            return Native.OS.WINDOWS;
        }
        if (osName.contains("Solaris") || osName.contains("SunOS")) {
            return Native.OS.SOLARIS;
        }
        throw new UnsupportedOperationException("Unsupported operating system: " + osName);
    }
    
    private static String resourceName() {
        final Native.OS os = os();
        final String packagePrefix = Native.class.getPackage().getName().replace('.', '/');
        return "/" + packagePrefix + "/" + os.name + "/" + arch() + "/liblz4-java." + os.libExtension;
    }
    
    public static synchronized boolean isLoaded() {
        return Native.loaded;
    }
    
    private static void cleanupOldTempLibs() {
        final String tempFolder = new File(System.getProperty("java.io.tmpdir")).getAbsolutePath();
        final File dir = new File(tempFolder);
        final File[] tempLibFiles = dir.listFiles((FilenameFilter)new Native.Native$1());
        if (tempLibFiles != null) {
            for (final File tempLibFile : tempLibFiles) {
                final File lckFile = new File(tempLibFile.getAbsolutePath() + ".lck");
                if (!lckFile.exists()) {
                    try {
                        tempLibFile.delete();
                    }
                    catch (final SecurityException e) {
                        System.err.println("Failed to delete old temp lib" + e.getMessage());
                    }
                }
            }
        }
    }
    
    public static synchronized void load() {
        if (Native.loaded) {
            return;
        }
        cleanupOldTempLibs();
        try {
            System.loadLibrary("lz4-java");
            Native.loaded = true;
        }
        catch (final UnsatisfiedLinkError unsatisfiedLinkError) {
            final String resourceName = resourceName();
            final InputStream is = Native.class.getResourceAsStream(resourceName);
            if (is == null) {
                throw new UnsupportedOperationException("Unsupported OS/arch, cannot find " + resourceName + ". Please try building from source.");
            }
            File tempLib = null;
            File tempLibLock = null;
            try {
                tempLibLock = File.createTempFile("liblz4-java-", "." + os().libExtension + ".lck");
                tempLib = new File(tempLibLock.getAbsolutePath().replaceFirst(".lck$", ""));
                try (final FileOutputStream out = new FileOutputStream(tempLib)) {
                    final byte[] buf = new byte[4096];
                    while (true) {
                        final int read = is.read(buf);
                        if (read == -1) {
                            break;
                        }
                        out.write(buf, 0, read);
                    }
                }
                System.load(tempLib.getAbsolutePath());
                Native.loaded = true;
            }
            catch (final IOException e) {
                throw new ExceptionInInitializerError("Cannot unpack liblz4-java: " + e);
            }
            finally {
                if (!Native.loaded) {
                    if (tempLib != null && tempLib.exists() && !tempLib.delete()) {
                        throw new ExceptionInInitializerError("Cannot unpack liblz4-java / cannot delete a temporary native library " + tempLib);
                    }
                    if (tempLibLock != null && tempLibLock.exists() && !tempLibLock.delete()) {
                        throw new ExceptionInInitializerError("Cannot unpack liblz4-java / cannot delete a temporary lock file " + tempLibLock);
                    }
                }
                else {
                    final String keepEnv = System.getenv("LZ4JAVA_KEEP_TEMP_JNI_LIB");
                    final String keepProp = System.getProperty("lz4java.jnilib.temp.keep");
                    if ((keepEnv == null || !keepEnv.equals("true")) && (keepProp == null || !keepProp.equals("true"))) {
                        tempLib.deleteOnExit();
                    }
                    tempLibLock.deleteOnExit();
                }
            }
        }
    }
    
    static {
        Native.loaded = false;
    }
}
