// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.util.internal;

import org.apache.logging.log4j.status.StatusLogger;
import org.apache.logging.log4j.Logger;

public final class SystemUtils
{
    private static final Logger LOGGER;
    
    private static String getJavaVendor() {
        try {
            return System.getProperty("java.vendor");
        }
        catch (final SecurityException e) {
            SystemUtils.LOGGER.warn("Unable to determine Java vendor.", e);
            return "Unknown";
        }
    }
    
    public static boolean isOsAndroid() {
        return getJavaVendor().contains("Android");
    }
    
    public static boolean isGraalVm() {
        try {
            return System.getProperty("org.graalvm.nativeimage.imagecode") != null;
        }
        catch (final SecurityException e) {
            SystemUtils.LOGGER.debug("Unable to determine if the current runtime is GraalVM.", e);
            return false;
        }
    }
    
    private SystemUtils() {
    }
    
    static {
        LOGGER = StatusLogger.getLogger();
    }
}
