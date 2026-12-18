// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.common.util;

import ca.spottedleaf.concurrentutil.numa.OSNuma;
import ca.spottedleaf.moonrise.common.PlatformHooks;
import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

public final class MoonriseConstants
{
    private static final Logger LOGGER;
    public static final int MAX_VIEW_DISTANCE;
    public static final boolean NUMA_ENABLE;
    
    private MoonriseConstants() {
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        MAX_VIEW_DISTANCE = Integer.getInteger(PlatformHooks.get().getBrand() + ".MaxViewDistance", 32);
        final boolean numaScheduling = Boolean.getBoolean(PlatformHooks.get().getBrand() + ".NumaScheduling");
        if (!numaScheduling) {
            NUMA_ENABLE = false;
            if (OSNuma.getNativeInstance().isAvailable()) {
                MoonriseConstants.LOGGER.info("NUMA enable flag is not set; however there is NUMA interaction support for this OS.");
                MoonriseConstants.LOGGER.info("Detected " + OSNuma.getNativeInstance().getTotalNumaNodes() + " NUMA nodes.");
            }
        }
        else {
            final OSNuma numa = OSNuma.getNativeInstance();
            if (!numa.isAvailable()) {
                NUMA_ENABLE = false;
                MoonriseConstants.LOGGER.info("NUMA enable flag is set; however there is no NUMA interaction support for this OS.");
            }
            else {
                NUMA_ENABLE = true;
                final int totalNodes = numa.getTotalNumaNodes();
                MoonriseConstants.LOGGER.info("NUMA enable flag is set. Detected " + totalNodes + " NUMA nodes, " + numa.getTotalCores() + " virtual cores.");
            }
        }
    }
}
