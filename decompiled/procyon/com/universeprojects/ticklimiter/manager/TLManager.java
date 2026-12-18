// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.ticklimiter.manager;

import com.universeprojects.ticklimiter.profiles.MinimalTLEngine;
import com.universeprojects.ticklimiter.profiles.DisabledTLEngine;
import ca.spottedleaf.moonrise.common.time.TickData;
import ca.spottedleaf.moonrise.common.time.TickTime;
import net.minecraft.server.MinecraftServer;
import com.universeprojects.config.UniverseConfig;
import com.universeprojects.ticklimiter.AbstractTLEngine;

public final class TLManager
{
    private static AbstractTLEngine tickLimiter;
    private static final AbstractTLEngine disabledTickLimiter;
    private static final AbstractTLEngine[] profileTypes;
    
    private TLManager() {
    }
    
    public static void tick() {
        if (!UniverseConfig.enableEfficientTickLimiter) {
            TLManager.tickLimiter = TLManager.disabledTickLimiter;
            return;
        }
        final TickData.TickReportData reportData = MinecraftServer.getServer().tickTimes1m.generateTickReport(null, System.nanoTime(), MinecraftServer.getServer().tickRateManager().nanosecondsPerTick());
        final double firstAverageTps = (reportData == null) ? 20.0 : reportData.timePerTickData().segmentAll().average();
        AbstractTLEngine selectedProfile = null;
        double selectedThreshold = Double.NEGATIVE_INFINITY;
        for (final AbstractTLEngine profile : TLManager.profileTypes) {
            final double threshold = profile.tickThreshold;
            if (firstAverageTps >= threshold && threshold > selectedThreshold) {
                selectedProfile = profile;
                selectedThreshold = threshold;
            }
        }
        if (selectedProfile != null && selectedProfile != TLManager.tickLimiter) {
            TLManager.tickLimiter = selectedProfile;
        }
        if (TLManager.tickLimiter == null) {
            TLManager.tickLimiter = TLManager.disabledTickLimiter;
        }
    }
    
    public static AbstractTLEngine getTickLimiter() {
        return TLManager.tickLimiter;
    }
    
    static {
        disabledTickLimiter = new DisabledTLEngine();
        profileTypes = new AbstractTLEngine[] { new DisabledTLEngine(), new MinimalTLEngine() };
    }
}
