package purpur;

import com.google.common.base.Throwables;
import com.google.common.collect.ImmutableMap;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.logging.Level;
import net.kyori.adventure.bossbar.BossBar$Color;
import net.kyori.adventure.bossbar.BossBar$Overlay;
import net.minecraft.server.MinecraftServer;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.event.inventory.InventoryType;
import purpur.command.PurpurCommand;
import purpur.command.tpsbar.TPSBarTask;

public class PurpurConfig {
   private static final String HEADER = "This is the main configuration file for Purpur.\nAs you can see, there's tons to configure. Some options may impact gameplay, so use\nwith caution, and make sure you know what each option does before configuring.\n\nIf you need help with the configuration or have any questions related to Purpur,\njoin us in our Discord guild.\n\nWebsite: https://purpurmc.org \nDocs: https://purpurmc.org/docs \n";
   private static File CONFIG_FILE;
   public static YamlConfiguration config;
   private static Map<String, Command> commands;
   public static int version;
   static boolean verbose;
   public static boolean useAlternateKeepAlive = false;
   public static int barrelRows = 3;
   public static int computedBarrelRows;
   public static boolean enderChestSixRows = false;
   public static boolean enderChestPermissionRows = false;
   public static String ramCommandOutput = "<green>Ram Usage: <used>/<xmx> (<percent>)";
   public static String rambarCommandOutput = "<green>Rambar toggled <onoff> for <target>";
   public static String commandRamBarTitle = "<gray>Ram<yellow>:</yellow> <used>/<xmx> (<percent>)";
   public static BossBar$Overlay commandRamBarProgressOverlay = BossBar$Overlay.NOTCHED_20;
   public static BossBar$Color commandRamBarProgressColorGood = BossBar$Color.GREEN;
   public static BossBar$Color commandRamBarProgressColorMedium = BossBar$Color.YELLOW;
   public static BossBar$Color commandRamBarProgressColorLow = BossBar$Color.RED;
   public static String commandRamBarTextColorGood = "<gradient:#55ff55:#00aa00><text></gradient>";
   public static String commandRamBarTextColorMedium = "<gradient:#ffff55:#ffaa00><text></gradient>";
   public static String commandRamBarTextColorLow = "<gradient:#ff5555:#aa0000><text></gradient>";
   public static int commandRamBarTickInterval = 20;
   public static String tpsbarCommandOutput = "<green>Tpsbar toggled <onoff> for <target>";
   public static String commandTPSBarTitle = "<gray>TPS<yellow>:</yellow> <tps> MSPT<yellow>:</yellow> <mspt> Ping<yellow>:</yellow> <ping>ms";
   public static BossBar$Overlay commandTPSBarProgressOverlay = BossBar$Overlay.NOTCHED_20;
   public static TPSBarTask.FillMode commandTPSBarProgressFillMode = TPSBarTask.FillMode.MSPT;
   public static BossBar$Color commandTPSBarProgressColorGood = BossBar$Color.GREEN;
   public static BossBar$Color commandTPSBarProgressColorMedium = BossBar$Color.YELLOW;
   public static BossBar$Color commandTPSBarProgressColorLow = BossBar$Color.RED;
   public static String commandTPSBarTextColorGood = "<gradient:#55ff55:#00aa00><text></gradient>";
   public static String commandTPSBarTextColorMedium = "<gradient:#ffff55:#ffaa00><text></gradient>";
   public static String commandTPSBarTextColorLow = "<gradient:#ff5555:#aa0000><text></gradient>";
   public static int commandTPSBarTickInterval = 20;

   public static void init(File configFile) {
      CONFIG_FILE = configFile;
      config = new YamlConfiguration();

      try {
         config.load(CONFIG_FILE);
      } catch (IOException var2) {
      } catch (InvalidConfigurationException ex) {
         Bukkit.getLogger().log(Level.SEVERE, "Could not load purpur.yml, please correct your syntax errors", ex);
         throw Throwables.propagate(ex);
      }

      config.options()
         .header(
            "This is the main configuration file for Purpur.\nAs you can see, there's tons to configure. Some options may impact gameplay, so use\nwith caution, and make sure you know what each option does before configuring.\n\nIf you need help with the configuration or have any questions related to Purpur,\njoin us in our Discord guild.\n\nWebsite: https://purpurmc.org \nDocs: https://purpurmc.org/docs \n"
         );
      config.options().copyDefaults(true);
      verbose = getBoolean("verbose", false);
      commands = new HashMap<>();
      commands.put("purpur", new PurpurCommand("purpur"));
      version = getInt("config-version", 33);
      set("config-version", 33);
      readConfig(PurpurConfig.class, null);
   }

   protected static void log(String s) {
      if (verbose) {
         log(Level.INFO, s);
      }
   }

   protected static void log(Level level, String s) {
      Bukkit.getLogger().log(level, s);
   }

   public static void registerCommands() {
      for (Entry<String, Command> entry : commands.entrySet()) {
         MinecraftServer.getServer().server.getCommandMap().register(entry.getKey(), "Purpur", entry.getValue());
      }
   }

   static void readConfig(Class<?> clazz, Object instance) {
      for (Method method : clazz.getDeclaredMethods()) {
         if (Modifier.isPrivate(method.getModifiers()) && method.getParameterTypes().length == 0 && method.getReturnType() == void.class) {
            try {
               method.setAccessible(true);
               method.invoke(instance);
            } catch (InvocationTargetException ex) {
               throw Throwables.propagate(ex.getCause());
            } catch (Exception ex) {
               Bukkit.getLogger().log(Level.SEVERE, "Error invoking " + method, ex);
            }
         }
      }

      try {
         config.save(CONFIG_FILE);
      } catch (IOException ex) {
         Bukkit.getLogger().log(Level.SEVERE, "Could not save " + CONFIG_FILE, ex);
      }
   }

   private static void set(String path, Object val) {
      config.addDefault(path, val);
      config.set(path, val);
   }

   private static String getString(String path, String def) {
      config.addDefault(path, def);
      return config.getString(path, config.getString(path));
   }

   private static boolean getBoolean(String path, boolean def) {
      config.addDefault(path, def);
      return config.getBoolean(path, config.getBoolean(path));
   }

   private static double getDouble(String path, double def) {
      config.addDefault(path, def);
      return config.getDouble(path, config.getDouble(path));
   }

   private static int getInt(String path, int def) {
      config.addDefault(path, def);
      return config.getInt(path, config.getInt(path));
   }

   private static <T> List getList(String path, T def) {
      config.addDefault(path, def);
      return config.getList(path, config.getList(path));
   }

   static Map<String, Object> getMap(String path, Map<String, Object> def) {
      if (def != null && config.getConfigurationSection(path) == null) {
         config.addDefault(path, def);
         return def;
      } else {
         return toMap(config.getConfigurationSection(path));
      }
   }

   private static Map<String, Object> toMap(ConfigurationSection section) {
      ImmutableMap.Builder<String, Object> builder = ImmutableMap.builder();
      if (section != null) {
         for (String key : section.getKeys(false)) {
            Object obj = section.get(key);
            if (obj != null) {
               builder.put(key, obj instanceof ConfigurationSection val ? toMap(val) : obj);
            }
         }
      }

      return builder.build();
   }

   private static void useAlternateKeepAlive() {
      useAlternateKeepAlive = getBoolean("settings.use-alternate-keepalive", useAlternateKeepAlive);
   }

   private static void blockSettings() {
      if (version < 3) {
         boolean oldValue = getBoolean("settings.barrel.packed-barrels", true);
         set("settings.blocks.barrel.six-rows", oldValue);
         set("settings.packed-barrels", null);
         oldValue = getBoolean("settings.large-ender-chests", true);
         set("settings.blocks.ender_chest.six-rows", oldValue);
         set("settings.large-ender-chests", null);
      }

      if (version < 20) {
         boolean oldValue = getBoolean("settings.blocks.barrel.six-rows", false);
         set("settings.blocks.barrel.rows", oldValue ? 6 : 3);
         set("settings.blocks.barrel.six-rows", null);
      }

      barrelRows = getInt("settings.blocks.barrel.rows", barrelRows);
      if (barrelRows < 1 || barrelRows > 6) {
         Bukkit.getLogger().severe("settings.blocks.barrel.rows must be 1-6, resetting to default");
         barrelRows = 3;
      }
      computedBarrelRows = switch (barrelRows) {
         case 1 -> 9;
         case 2 -> 18;
         default -> 27;
         case 4 -> 36;
         case 5 -> 45;
         case 6 -> 54;
      };
      InventoryType.BARREL.setDefaultSize(computedBarrelRows);
      enderChestSixRows = getBoolean("settings.blocks.ender_chest.six-rows", enderChestSixRows);
      InventoryType.ENDER_CHEST.setDefaultSize(enderChestSixRows ? 54 : 27);
      enderChestPermissionRows = getBoolean("settings.blocks.ender_chest.use-permissions-for-rows", enderChestPermissionRows);
   }

   private static void commandSettings() {
      ramCommandOutput = getString("settings.messages.ram-command-output", ramCommandOutput);
      rambarCommandOutput = getString("settings.messages.rambar-command-output", rambarCommandOutput);
      commandRamBarTitle = getString("settings.command.rambar.title", commandRamBarTitle);
      commandRamBarProgressOverlay = BossBar$Overlay.valueOf(getString("settings.command.rambar.overlay", commandRamBarProgressOverlay.name()));
      commandRamBarProgressColorGood = BossBar$Color.valueOf(getString("settings.command.rambar.progress-color.good", commandRamBarProgressColorGood.name()));
      commandRamBarProgressColorMedium = BossBar$Color.valueOf(
         getString("settings.command.rambar.progress-color.medium", commandRamBarProgressColorMedium.name())
      );
      commandRamBarProgressColorLow = BossBar$Color.valueOf(getString("settings.command.rambar.progress-color.low", commandRamBarProgressColorLow.name()));
      commandRamBarTextColorGood = getString("settings.command.rambar.text-color.good", commandRamBarTextColorGood);
      commandRamBarTextColorMedium = getString("settings.command.rambar.text-color.medium", commandRamBarTextColorMedium);
      commandRamBarTextColorLow = getString("settings.command.rambar.text-color.low", commandRamBarTextColorLow);
      commandRamBarTickInterval = getInt("settings.command.rambar.tick-interval", commandRamBarTickInterval);
      tpsbarCommandOutput = getString("settings.messages.tpsbar-command-output", tpsbarCommandOutput);
      commandTPSBarTitle = getString("settings.command.tpsbar.title", commandTPSBarTitle);
      commandTPSBarProgressOverlay = BossBar$Overlay.valueOf(getString("settings.command.tpsbar.overlay", commandTPSBarProgressOverlay.name()));
      commandTPSBarProgressFillMode = TPSBarTask.FillMode.valueOf(getString("settings.command.tpsbar.fill-mode", commandTPSBarProgressFillMode.name()));
      commandTPSBarProgressColorGood = BossBar$Color.valueOf(getString("settings.command.tpsbar.progress-color.good", commandTPSBarProgressColorGood.name()));
      commandTPSBarProgressColorMedium = BossBar$Color.valueOf(
         getString("settings.command.tpsbar.progress-color.medium", commandTPSBarProgressColorMedium.name())
      );
      commandTPSBarProgressColorLow = BossBar$Color.valueOf(getString("settings.command.tpsbar.progress-color.low", commandTPSBarProgressColorLow.name()));
      commandTPSBarTextColorGood = getString("settings.command.tpsbar.text-color.good", commandTPSBarTextColorGood);
      commandTPSBarTextColorMedium = getString("settings.command.tpsbar.text-color.medium", commandTPSBarTextColorMedium);
      commandTPSBarTextColorLow = getString("settings.command.tpsbar.text-color.low", commandTPSBarTextColorLow);
      commandTPSBarTickInterval = getInt("settings.command.tpsbar.tick-interval", commandTPSBarTickInterval);
   }
}
