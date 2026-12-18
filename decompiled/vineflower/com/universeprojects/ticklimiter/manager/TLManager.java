package com.universeprojects.ticklimiter.manager;

import ca.spottedleaf.moonrise.common.time.TickData;
import com.universeprojects.config.UniverseConfig;
import com.universeprojects.ticklimiter.AbstractTLEngine;
import com.universeprojects.ticklimiter.profiles.DisabledTLEngine;
import com.universeprojects.ticklimiter.profiles.MinimalTLEngine;
import net.minecraft.server.MinecraftServer;

public final class TLManager {
   private static AbstractTLEngine tickLimiter;
   private static final AbstractTLEngine disabledTickLimiter = new DisabledTLEngine();
   private static final AbstractTLEngine[] profileTypes = new AbstractTLEngine[]{new DisabledTLEngine(), new MinimalTLEngine()};

   private TLManager() {
   }

   public static void tick() {
      if (!UniverseConfig.enableEfficientTickLimiter) {
         tickLimiter = disabledTickLimiter;
      } else {
         TickData.TickReportData reportData = MinecraftServer.getServer()
            .tickTimes1m
            .generateTickReport(null, System.nanoTime(), MinecraftServer.getServer().tickRateManager().nanosecondsPerTick());
         double firstAverageTps = reportData == null ? 20.0 : reportData.timePerTickData().segmentAll().average();
         AbstractTLEngine selectedProfile = null;
         double selectedThreshold = Double.NEGATIVE_INFINITY;

         for (AbstractTLEngine profile : profileTypes) {
            double threshold = profile.tickThreshold;
            if (firstAverageTps >= threshold && threshold > selectedThreshold) {
               selectedProfile = profile;
               selectedThreshold = threshold;
            }
         }

         if (selectedProfile != null && selectedProfile != tickLimiter) {
            tickLimiter = selectedProfile;
         }

         if (tickLimiter == null) {
            tickLimiter = disabledTickLimiter;
         }
      }
   }

   public static AbstractTLEngine getTickLimiter() {
      return tickLimiter;
   }
}
