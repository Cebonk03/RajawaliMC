// 
// Decompiled by Procyon v0.6.0
// 

package purpur;

import org.bukkit.event.inventory.InventoryType;
import com.google.common.collect.ImmutableMap;
import org.bukkit.configuration.ConfigurationSection;
import java.util.List;
import java.lang.reflect.Method;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Modifier;
import java.util.Iterator;
import net.minecraft.server.MinecraftServer;
import purpur.command.PurpurCommand;
import java.util.HashMap;
import org.bukkit.configuration.InvalidConfigurationException;
import com.google.common.base.Throwables;
import java.util.logging.Level;
import org.bukkit.Bukkit;
import java.io.IOException;
import purpur.command.tpsbar.TPSBarTask;
import net.kyori.adventure.bossbar.BossBar;
import org.bukkit.command.Command;
import java.util.Map;
import org.bukkit.configuration.file.YamlConfiguration;
import java.io.File;

public class PurpurConfig
{
    private static final String HEADER = """
                                         This is the main configuration file for Purpur.
                                         As you can see, there's tons to configure. Some options may impact gameplay, so use
                                         with caution, and make sure you know what each option does before configuring.
                                         
                                         If you need help with the configuration or have any questions related to Purpur,
                                         join us in our Discord guild.
                                         
                                         Website: https://purpurmc.org 
                                         Docs: https://purpurmc.org/docs 
                                         """;
    private static File CONFIG_FILE;
    public static YamlConfiguration config;
    private static Map<String, Command> commands;
    public static int version;
    static boolean verbose;
    public static boolean useAlternateKeepAlive;
    public static int barrelRows;
    public static int computedBarrelRows;
    public static boolean enderChestSixRows;
    public static boolean enderChestPermissionRows;
    public static String ramCommandOutput;
    public static String rambarCommandOutput;
    public static String commandRamBarTitle;
    public static BossBar.Overlay commandRamBarProgressOverlay;
    public static BossBar.Color commandRamBarProgressColorGood;
    public static BossBar.Color commandRamBarProgressColorMedium;
    public static BossBar.Color commandRamBarProgressColorLow;
    public static String commandRamBarTextColorGood;
    public static String commandRamBarTextColorMedium;
    public static String commandRamBarTextColorLow;
    public static int commandRamBarTickInterval;
    public static String tpsbarCommandOutput;
    public static String commandTPSBarTitle;
    public static BossBar.Overlay commandTPSBarProgressOverlay;
    public static TPSBarTask.FillMode commandTPSBarProgressFillMode;
    public static BossBar.Color commandTPSBarProgressColorGood;
    public static BossBar.Color commandTPSBarProgressColorMedium;
    public static BossBar.Color commandTPSBarProgressColorLow;
    public static String commandTPSBarTextColorGood;
    public static String commandTPSBarTextColorMedium;
    public static String commandTPSBarTextColorLow;
    public static int commandTPSBarTickInterval;
    
    public static void init(final File configFile) {
        PurpurConfig.CONFIG_FILE = configFile;
        PurpurConfig.config = new YamlConfiguration();
        try {
            PurpurConfig.config.load(PurpurConfig.CONFIG_FILE);
        }
        catch (final IOException ex2) {}
        catch (final InvalidConfigurationException ex) {
            Bukkit.getLogger().log(Level.SEVERE, "Could not load purpur.yml, please correct your syntax errors", ex);
            throw Throwables.propagate((Throwable)ex);
        }
        PurpurConfig.config.options().header("""
                                             This is the main configuration file for Purpur.
                                             As you can see, there's tons to configure. Some options may impact gameplay, so use
                                             with caution, and make sure you know what each option does before configuring.
                                             
                                             If you need help with the configuration or have any questions related to Purpur,
                                             join us in our Discord guild.
                                             
                                             Website: https://purpurmc.org 
                                             Docs: https://purpurmc.org/docs 
                                             """);
        PurpurConfig.config.options().copyDefaults(true);
        PurpurConfig.verbose = getBoolean("verbose", false);
        (PurpurConfig.commands = new HashMap<String, Command>()).put("purpur", new PurpurCommand("purpur"));
        PurpurConfig.version = getInt("config-version", 33);
        set("config-version", 33);
        readConfig(PurpurConfig.class, null);
    }
    
    protected static void log(final String s) {
        if (PurpurConfig.verbose) {
            log(Level.INFO, s);
        }
    }
    
    protected static void log(final Level level, final String s) {
        Bukkit.getLogger().log(level, s);
    }
    
    public static void registerCommands() {
        for (final Map.Entry<String, Command> entry : PurpurConfig.commands.entrySet()) {
            MinecraftServer.getServer().server.getCommandMap().register(entry.getKey(), "Purpur", entry.getValue());
        }
    }
    
    static void readConfig(final Class<?> clazz, final Object instance) {
        final Method[] declaredMethods = clazz.getDeclaredMethods();
        for (int length = declaredMethods.length, i = 0; i < length; ++i) {
            final Method method = declaredMethods[i];
            if (Modifier.isPrivate(method.getModifiers()) && method.getParameterTypes().length == 0 && method.getReturnType() == Void.TYPE) {
                try {
                    method.setAccessible(true);
                    method.invoke(instance, new Object[0]);
                }
                catch (final InvocationTargetException ex) {
                    throw Throwables.propagate(ex.getCause());
                }
                catch (final Exception ex2) {
                    Bukkit.getLogger().log(Level.SEVERE, "Error invoking " + String.valueOf(method), (Throwable)ex2);
                }
            }
        }
        try {
            PurpurConfig.config.save(PurpurConfig.CONFIG_FILE);
        }
        catch (final IOException ex3) {
            Bukkit.getLogger().log(Level.SEVERE, "Could not save " + String.valueOf(PurpurConfig.CONFIG_FILE), (Throwable)ex3);
        }
    }
    
    private static void set(final String path, final Object val) {
        PurpurConfig.config.addDefault(path, val);
        PurpurConfig.config.set(path, val);
    }
    
    private static String getString(final String path, final String def) {
        PurpurConfig.config.addDefault(path, def);
        return PurpurConfig.config.getString(path, PurpurConfig.config.getString(path));
    }
    
    private static boolean getBoolean(final String path, final boolean def) {
        PurpurConfig.config.addDefault(path, def);
        return PurpurConfig.config.getBoolean(path, PurpurConfig.config.getBoolean(path));
    }
    
    private static double getDouble(final String path, final double def) {
        PurpurConfig.config.addDefault(path, def);
        return PurpurConfig.config.getDouble(path, PurpurConfig.config.getDouble(path));
    }
    
    private static int getInt(final String path, final int def) {
        PurpurConfig.config.addDefault(path, def);
        return PurpurConfig.config.getInt(path, PurpurConfig.config.getInt(path));
    }
    
    private static <T> List getList(final String path, final T def) {
        PurpurConfig.config.addDefault(path, def);
        return PurpurConfig.config.getList(path, PurpurConfig.config.getList(path));
    }
    
    static Map<String, Object> getMap(final String path, final Map<String, Object> def) {
        if (def != null && PurpurConfig.config.getConfigurationSection(path) == null) {
            PurpurConfig.config.addDefault(path, def);
            return def;
        }
        return toMap(PurpurConfig.config.getConfigurationSection(path));
    }
    
    private static Map<String, Object> toMap(final ConfigurationSection section) {
        final ImmutableMap.Builder<String, Object> builder = ImmutableMap.builder();
        if (section != null) {
            for (final String key : section.getKeys(false)) {
                final Object obj = section.get(key);
                if (obj != null) {
                    final ImmutableMap.Builder<String, Object> builder2 = builder;
                    final String key2 = key;
                    Object map;
                    if (obj instanceof final ConfigurationSection val) {
                        map = toMap(val);
                    }
                    else {
                        map = obj;
                    }
                    builder2.put(key2, map);
                }
            }
        }
        return builder.build();
    }
    
    private static void useAlternateKeepAlive() {
        PurpurConfig.useAlternateKeepAlive = getBoolean("settings.use-alternate-keepalive", PurpurConfig.useAlternateKeepAlive);
    }
    
    private static void blockSettings() {
        if (PurpurConfig.version < 3) {
            boolean oldValue = getBoolean("settings.barrel.packed-barrels", true);
            set("settings.blocks.barrel.six-rows", oldValue);
            set("settings.packed-barrels", null);
            oldValue = getBoolean("settings.large-ender-chests", true);
            set("settings.blocks.ender_chest.six-rows", oldValue);
            set("settings.large-ender-chests", null);
        }
        if (PurpurConfig.version < 20) {
            final boolean oldValue = getBoolean("settings.blocks.barrel.six-rows", false);
            set("settings.blocks.barrel.rows", oldValue ? 6 : 3);
            set("settings.blocks.barrel.six-rows", null);
        }
        PurpurConfig.barrelRows = getInt("settings.blocks.barrel.rows", PurpurConfig.barrelRows);
        if (PurpurConfig.barrelRows < 1 || PurpurConfig.barrelRows > 6) {
            Bukkit.getLogger().severe("settings.blocks.barrel.rows must be 1-6, resetting to default");
            PurpurConfig.barrelRows = 3;
        }
        PurpurConfig.computedBarrelRows = switch (PurpurConfig.barrelRows) {
            case 6 -> 54;
            case 5 -> 45;
            case 4 -> 36;
            case 2 -> 18;
            case 1 -> 9;
            default -> 27;
        };
        InventoryType.BARREL.setDefaultSize(PurpurConfig.computedBarrelRows);
        PurpurConfig.enderChestSixRows = getBoolean("settings.blocks.ender_chest.six-rows", PurpurConfig.enderChestSixRows);
        InventoryType.ENDER_CHEST.setDefaultSize(PurpurConfig.enderChestSixRows ? 54 : 27);
        PurpurConfig.enderChestPermissionRows = getBoolean("settings.blocks.ender_chest.use-permissions-for-rows", PurpurConfig.enderChestPermissionRows);
    }
    
    private static void commandSettings() {
        PurpurConfig.ramCommandOutput = getString("settings.messages.ram-command-output", PurpurConfig.ramCommandOutput);
        PurpurConfig.rambarCommandOutput = getString("settings.messages.rambar-command-output", PurpurConfig.rambarCommandOutput);
        PurpurConfig.commandRamBarTitle = getString("settings.command.rambar.title", PurpurConfig.commandRamBarTitle);
        PurpurConfig.commandRamBarProgressOverlay = BossBar.Overlay.valueOf(getString("settings.command.rambar.overlay", PurpurConfig.commandRamBarProgressOverlay.name()));
        PurpurConfig.commandRamBarProgressColorGood = BossBar.Color.valueOf(getString("settings.command.rambar.progress-color.good", PurpurConfig.commandRamBarProgressColorGood.name()));
        PurpurConfig.commandRamBarProgressColorMedium = BossBar.Color.valueOf(getString("settings.command.rambar.progress-color.medium", PurpurConfig.commandRamBarProgressColorMedium.name()));
        PurpurConfig.commandRamBarProgressColorLow = BossBar.Color.valueOf(getString("settings.command.rambar.progress-color.low", PurpurConfig.commandRamBarProgressColorLow.name()));
        PurpurConfig.commandRamBarTextColorGood = getString("settings.command.rambar.text-color.good", PurpurConfig.commandRamBarTextColorGood);
        PurpurConfig.commandRamBarTextColorMedium = getString("settings.command.rambar.text-color.medium", PurpurConfig.commandRamBarTextColorMedium);
        PurpurConfig.commandRamBarTextColorLow = getString("settings.command.rambar.text-color.low", PurpurConfig.commandRamBarTextColorLow);
        PurpurConfig.commandRamBarTickInterval = getInt("settings.command.rambar.tick-interval", PurpurConfig.commandRamBarTickInterval);
        PurpurConfig.tpsbarCommandOutput = getString("settings.messages.tpsbar-command-output", PurpurConfig.tpsbarCommandOutput);
        PurpurConfig.commandTPSBarTitle = getString("settings.command.tpsbar.title", PurpurConfig.commandTPSBarTitle);
        PurpurConfig.commandTPSBarProgressOverlay = BossBar.Overlay.valueOf(getString("settings.command.tpsbar.overlay", PurpurConfig.commandTPSBarProgressOverlay.name()));
        PurpurConfig.commandTPSBarProgressFillMode = TPSBarTask.FillMode.valueOf(getString("settings.command.tpsbar.fill-mode", PurpurConfig.commandTPSBarProgressFillMode.name()));
        PurpurConfig.commandTPSBarProgressColorGood = BossBar.Color.valueOf(getString("settings.command.tpsbar.progress-color.good", PurpurConfig.commandTPSBarProgressColorGood.name()));
        PurpurConfig.commandTPSBarProgressColorMedium = BossBar.Color.valueOf(getString("settings.command.tpsbar.progress-color.medium", PurpurConfig.commandTPSBarProgressColorMedium.name()));
        PurpurConfig.commandTPSBarProgressColorLow = BossBar.Color.valueOf(getString("settings.command.tpsbar.progress-color.low", PurpurConfig.commandTPSBarProgressColorLow.name()));
        PurpurConfig.commandTPSBarTextColorGood = getString("settings.command.tpsbar.text-color.good", PurpurConfig.commandTPSBarTextColorGood);
        PurpurConfig.commandTPSBarTextColorMedium = getString("settings.command.tpsbar.text-color.medium", PurpurConfig.commandTPSBarTextColorMedium);
        PurpurConfig.commandTPSBarTextColorLow = getString("settings.command.tpsbar.text-color.low", PurpurConfig.commandTPSBarTextColorLow);
        PurpurConfig.commandTPSBarTickInterval = getInt("settings.command.tpsbar.tick-interval", PurpurConfig.commandTPSBarTickInterval);
    }
    
    static {
        PurpurConfig.useAlternateKeepAlive = false;
        PurpurConfig.barrelRows = 3;
        PurpurConfig.enderChestSixRows = false;
        PurpurConfig.enderChestPermissionRows = false;
        PurpurConfig.ramCommandOutput = "<green>Ram Usage: <used>/<xmx> (<percent>)";
        PurpurConfig.rambarCommandOutput = "<green>Rambar toggled <onoff> for <target>";
        PurpurConfig.commandRamBarTitle = "<gray>Ram<yellow>:</yellow> <used>/<xmx> (<percent>)";
        PurpurConfig.commandRamBarProgressOverlay = BossBar.Overlay.NOTCHED_20;
        PurpurConfig.commandRamBarProgressColorGood = BossBar.Color.GREEN;
        PurpurConfig.commandRamBarProgressColorMedium = BossBar.Color.YELLOW;
        PurpurConfig.commandRamBarProgressColorLow = BossBar.Color.RED;
        PurpurConfig.commandRamBarTextColorGood = "<gradient:#55ff55:#00aa00><text></gradient>";
        PurpurConfig.commandRamBarTextColorMedium = "<gradient:#ffff55:#ffaa00><text></gradient>";
        PurpurConfig.commandRamBarTextColorLow = "<gradient:#ff5555:#aa0000><text></gradient>";
        PurpurConfig.commandRamBarTickInterval = 20;
        PurpurConfig.tpsbarCommandOutput = "<green>Tpsbar toggled <onoff> for <target>";
        PurpurConfig.commandTPSBarTitle = "<gray>TPS<yellow>:</yellow> <tps> MSPT<yellow>:</yellow> <mspt> Ping<yellow>:</yellow> <ping>ms";
        PurpurConfig.commandTPSBarProgressOverlay = BossBar.Overlay.NOTCHED_20;
        PurpurConfig.commandTPSBarProgressFillMode = TPSBarTask.FillMode.MSPT;
        PurpurConfig.commandTPSBarProgressColorGood = BossBar.Color.GREEN;
        PurpurConfig.commandTPSBarProgressColorMedium = BossBar.Color.YELLOW;
        PurpurConfig.commandTPSBarProgressColorLow = BossBar.Color.RED;
        PurpurConfig.commandTPSBarTextColorGood = "<gradient:#55ff55:#00aa00><text></gradient>";
        PurpurConfig.commandTPSBarTextColorMedium = "<gradient:#ffff55:#ffaa00><text></gradient>";
        PurpurConfig.commandTPSBarTextColorLow = "<gradient:#ff5555:#aa0000><text></gradient>";
        PurpurConfig.commandTPSBarTickInterval = 20;
    }
}
