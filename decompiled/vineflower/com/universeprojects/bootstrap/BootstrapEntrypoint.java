package com.universeprojects.bootstrap;

import com.universeprojects.config.UniverseConfig;
import java.io.File;
import java.util.ArrayList;
import org.bukkit.craftbukkit.Main;

public final class BootstrapEntrypoint {
   private static final String DEFAULT_UNIVERSE_SETTINGS = "universespigot.yml";
   private static final String LONG_UNIVERSE_SETTINGS = "--universe-settings";
   private static final String SHORT_UNIVERSE_SETTINGS = "-universe-settings";

   private BootstrapEntrypoint() {
   }

   public static void main(String[] var0) throws Exception {
      BootstrapEntrypoint.ResolvedLaunchArguments var1 = resolveUniverseSettingsFile(var0);

      try {
         UniverseConfig.init(var1.universeSettingsFile());
      } catch (Throwable var3) {
         System.err.println("[bootstrap] Failed to initialize UniverseSpigot settings from " + var1.universeSettingsFile() + ": " + var3);
      }

      Main.main(var1.forwardedArgs());
   }

   private static BootstrapEntrypoint.ResolvedLaunchArguments resolveUniverseSettingsFile(String[] var0) {
      ArrayList var1 = new ArrayList(var0.length);
      File var2 = null;

      for (int var3 = 0; var3 < var0.length; var3++) {
         String var4 = var0[var3];
         if (var4 != null && !var4.isBlank()) {
            if ("--universe-settings".equals(var4) || "-universe-settings".equals(var4) || "universe-settings".equals(var4)) {
               if (var3 + 1 < var0.length) {
                  String var7 = var0[var3 + 1];
                  if (var7 != null && !var7.isBlank()) {
                     var2 = new File(var7);
                     var3++;
                  }
               }
            } else if (var4.startsWith("--universe-settings=")) {
               String var5 = var4.substring("--universe-settings=".length());
               if (!var5.isBlank()) {
                  var2 = new File(var5);
               }
            } else if (var4.startsWith("-universe-settings=")) {
               String var6 = var4.substring("-universe-settings=".length());
               if (!var6.isBlank()) {
                  var2 = new File(var6);
               }
            } else {
               var1.add(var4);
            }
         }
      }

      if (var2 == null) {
         var2 = new File("universespigot.yml");
      }

      return new BootstrapEntrypoint.ResolvedLaunchArguments(var2, var1.toArray(String[]::new));
   }

   private record ResolvedLaunchArguments(File universeSettingsFile, String[] forwardedArgs) {
   }
}
