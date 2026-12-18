package com.universeprojects.recovery;

import io.papermc.paper.pluginremap.reflect.PaperReflectionHolder;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

public final class RecoveryLoaderPlugin extends JavaPlugin implements CommandExecutor {
   private static final String RESOURCE_LIST = "force-load-classes.txt";
   private static final int REPORT_PREVIEW_LIMIT = 20;
   private static final int LOG_PREVIEW_LIMIT = 120;
   private Set<String> configuredTargets = Set.of();

   @Override
   public void onEnable() {
      this.configuredTargets = this.loadTargetClasses();
      if (this.configuredTargets.isEmpty()) {
         this.getLogger().warning("No target classes found to force-load.");
      } else {
         Bukkit.getScheduler().runTaskLater(this, () -> this.forceLoadAndLog(this.configuredTargets), 40L);
         Bukkit.getScheduler().runTaskLater(this, () -> this.forceLoadAndLog(this.configuredTargets), 200L);
      }

      if (this.getCommand("recovery") != null) {
         this.getCommand("recovery").setExecutor(this);
      }
   }

   private Set<String> loadTargetClasses() {
      LinkedHashSet var1 = new LinkedHashSet();
      InputStream var2 = this.getResource("force-load-classes.txt");
      if (var2 == null) {
         return var1;
      }

      String var4;
      try (BufferedReader var3 = new BufferedReader(new InputStreamReader(var2, StandardCharsets.UTF_8))) {
         while ((var4 = var3.readLine()) != null) {
            String var5 = var4.trim();
            if (!var5.isEmpty() && !var5.startsWith("#")) {
               String var6 = this.normalizeClassName(var5);
               if (!var6.isEmpty()) {
                  var1.add(var6);
               }
            }
         }
      } catch (IOException var9) {
         this.getLogger().warning("Failed reading force-load-classes.txt: " + var9.getMessage());
      }

      return var1;
   }

   private String normalizeClassName(String var1) {
      String var2 = var1;
      if (var2.endsWith(".class")) {
         var2 = var2.substring(0, var2.length() - ".class".length());
      }

      var2 = var2.replace('/', '.').replace('\\', '.');
      var2 = var2.trim();
      if (var2.isEmpty()) {
         return "";
      } else {
         String var3 = var2.toLowerCase(Locale.ROOT);
         if (var3.startsWith("java.") || var3.startsWith("javax.") || var3.startsWith("jdk.") || var3.startsWith("sun.") || var3.startsWith("com.sun.")) {
            return "";
         } else if (!var2.contains(".")) {
            return "";
         } else {
            return !var2.contains(" ") && !var2.contains(";") && !var2.startsWith("[") && !var2.endsWith(".") ? var2 : "";
         }
      }
   }

   private void forceLoadAndLog(Set<String> var1) {
      RecoveryLoaderPlugin.LoadResult var2 = this.forceLoad(var1);
      this.logResult(var2);
   }

   private RecoveryLoaderPlugin.LoadResult forceLoad(Collection<String> var1) {
      List var2 = this.collectCandidateClassLoaders();
      int var3 = 0;
      int var4 = 0;
      int var5 = 0;
      ArrayList var6 = new ArrayList();
      ArrayList var7 = new ArrayList();

      for (String var9 : var1) {
         boolean var10 = false;
         boolean var11 = false;
         Throwable var12 = null;
         RecoveryLoaderPlugin.LoadAttempt var13 = this.tryLoadAcrossClassLoaders(var9, var2);
         var10 = var13.loaded;
         var11 = var13.observedError;
         var12 = var13.lastError;
         if (!var10 && var9.contains("$")) {
            String var14 = var9.substring(0, var9.indexOf(36));
            RecoveryLoaderPlugin.LoadAttempt var15 = this.tryLoadAcrossClassLoaders(var14, var2);
            if (var15.loaded && var15.loadedClassLoader != null) {
               try {
                  Class.forName(var9, false, var15.loadedClassLoader);
                  var10 = true;
               } catch (ClassNotFoundException var17) {
               } catch (Throwable var18) {
                  var11 = true;
                  var12 = var18;
               }
            } else if (var15.observedError) {
               var11 = true;
               var12 = var15.lastError;
            }
         }

         if (!var10) {
            try {
               PaperReflectionHolder.forName(var9);
               var10 = true;
            } catch (ClassNotFoundException var19) {
            } catch (Throwable var20) {
               var11 = true;
               var12 = var20;
            }
         }

         if (var10) {
            var3++;
         } else if (var11) {
            var5++;
            if (var12 == null) {
               var7.add(var9 + " -> unknown failure");
            } else {
               var7.add(var9 + " -> " + var12.getClass().getSimpleName() + ": " + var12.getMessage());
            }
         } else {
            var4++;
            var6.add(var9);
         }
      }

      return new RecoveryLoaderPlugin.LoadResult(var1.size(), var3, var4, var5, var6, var7);
   }

   private List<ClassLoader> collectCandidateClassLoaders() {
      LinkedHashSet var1 = new LinkedHashSet();
      ClassLoader var2 = Bukkit.getServer().getClass().getClassLoader();
      ClassLoader var3 = Thread.currentThread().getContextClassLoader();
      ClassLoader var4 = this.getClass().getClassLoader();
      ClassLoader var5 = Bukkit.class.getClassLoader();
      ClassLoader var6 = ClassLoader.getSystemClassLoader();
      var1.add(var2);
      var1.add(var3);
      var1.add(var4);
      var1.add(var5);
      var1.add(var6);

      try {
         for (Thread var8 : Thread.getAllStackTraces().keySet()) {
            if (var8 != null) {
               ClassLoader var9 = var8.getContextClassLoader();
               if (var9 != null) {
                  var1.add(var9);
               }
            }
         }
      } catch (Throwable var10) {
      }

      ArrayList var11 = new ArrayList();

      for (ClassLoader var13 : var1) {
         if (var13 != null) {
            var11.add(var13);
         }
      }

      return var11;
   }

   private RecoveryLoaderPlugin.LoadAttempt tryLoadAcrossClassLoaders(String var1, List<ClassLoader> var2) {
      boolean var3 = false;
      Throwable var4 = null;

      for (ClassLoader var6 : var2) {
         try {
            Class var7 = Class.forName(var1, false, var6);
            return new RecoveryLoaderPlugin.LoadAttempt(true, var3, var4, var7.getClassLoader());
         } catch (ClassNotFoundException var8) {
         } catch (Throwable var9) {
            var3 = true;
            var4 = var9;
         }
      }

      return new RecoveryLoaderPlugin.LoadAttempt(false, var3, var4, null);
   }

   private void logResult(RecoveryLoaderPlugin.LoadResult var1) {
      this.getLogger().info("Force-load summary: targets=" + var1.targets + " loaded=" + var1.loaded + " missing=" + var1.missing + " failed=" + var1.failed);
      this.logPreviewToServerLog("MISSING", var1.missingNames, false);
      this.logPreviewToServerLog("FAILED", var1.failedNames, true);
   }

   private void logPreviewToServerLog(String var1, List<String> var2, boolean var3) {
      if (!var2.isEmpty()) {
         int var4 = Math.min(var2.size(), 120);

         for (int var5 = 0; var5 < var4; var5++) {
            if (var3) {
               this.getLogger().warning(var1 + ": " + (String)var2.get(var5));
            } else {
               this.getLogger().info(var1 + ": " + (String)var2.get(var5));
            }
         }

         if (var2.size() > var4) {
            String var6 = var1 + " additional=" + (var2.size() - var4) + " (suppressed)";
            if (var3) {
               this.getLogger().warning(var6);
            } else {
               this.getLogger().info(var6);
            }
         }
      }
   }

   @Override
   public boolean onCommand(CommandSender var1, Command var2, String var3, String[] var4) {
      if (var4.length != 0 && !"report".equalsIgnoreCase(var4[0])) {
         if ("load".equalsIgnoreCase(var4[0])) {
            if (var4.length < 2) {
               var1.sendMessage("[recovery] usage: /recovery load <class1> <class2> ...");
               return true;
            }

            LinkedHashSet var8 = new LinkedHashSet();

            for (int var6 = 1; var6 < var4.length; var6++) {
               String var7 = this.normalizeClassName(var4[var6]);
               if (!var7.isEmpty()) {
                  var8.add(var7);
               }
            }

            if (var8.isEmpty()) {
               var1.sendMessage("[recovery] no valid class names provided.");
               return true;
            } else {
               RecoveryLoaderPlugin.LoadResult var9 = this.forceLoad(var8);
               this.logResult(var9);
               var1.sendMessage("[recovery] ad-hoc targets=" + var9.targets + " loaded=" + var9.loaded + " missing=" + var9.missing + " failed=" + var9.failed);
               this.sendPreview(var1, "missing", var9.missingNames);
               this.sendPreview(var1, "failed", var9.failedNames);
               return true;
            }
         } else {
            var1.sendMessage("[recovery] usage: /recovery [report|load <class1> <class2> ...]");
            return true;
         }
      } else {
         RecoveryLoaderPlugin.LoadResult var5 = this.forceLoad(this.configuredTargets);
         this.logResult(var5);
         var1.sendMessage("[recovery] targets=" + var5.targets + " loaded=" + var5.loaded + " missing=" + var5.missing + " failed=" + var5.failed);
         this.sendPreview(var1, "missing", var5.missingNames);
         this.sendPreview(var1, "failed", var5.failedNames);
         return true;
      }
   }

   private void sendPreview(CommandSender var1, String var2, List<String> var3) {
      if (!var3.isEmpty()) {
         int var4 = Math.min(var3.size(), 20);

         for (int var5 = 0; var5 < var4; var5++) {
            var1.sendMessage("[recovery] " + var2 + ": " + (String)var3.get(var5));
         }

         if (var3.size() > var4) {
            var1.sendMessage("[recovery] " + var2 + " additional=" + (var3.size() - var4));
         }
      }
   }

   private static final class LoadAttempt {
      private final boolean loaded;
      private final boolean observedError;
      private final Throwable lastError;
      private final ClassLoader loadedClassLoader;

      private LoadAttempt(boolean var1, boolean var2, Throwable var3, ClassLoader var4) {
         this.loaded = var1;
         this.observedError = var2;
         this.lastError = var3;
         this.loadedClassLoader = var4;
      }
   }

   private static final class LoadResult {
      private final int targets;
      private final int loaded;
      private final int missing;
      private final int failed;
      private final List<String> missingNames;
      private final List<String> failedNames;

      private LoadResult(int var1, int var2, int var3, int var4, List<String> var5, List<String> var6) {
         this.targets = var1;
         this.loaded = var2;
         this.missing = var3;
         this.failed = var4;
         this.missingNames = var5;
         this.failedNames = var6;
      }
   }
}
