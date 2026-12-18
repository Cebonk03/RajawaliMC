/*
 * Decompiled with CFR 0.152.
 */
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
import java.util.logging.Level;
import net.kyori.adventure.bossbar.BossBar;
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
    private static transient /* synthetic */ String GPfkWvoZRr = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void init(File configFile) {
        CONFIG_FILE = configFile;
        config = new YamlConfiguration();
        try {
            config.load(CONFIG_FILE);
        }
        catch (IOException iOException) {
        }
        catch (InvalidConfigurationException ex) {
            Bukkit.getLogger().log(Level.SEVERE, "Could not load purpur.yml, please correct your syntax errors", ex);
            throw Throwables.propagate(ex);
        }
        config.options().header(HEADER);
        config.options().copyDefaults(true);
        verbose = PurpurConfig.getBoolean("verbose", false);
        commands = new HashMap<String, Command>();
        commands.put("purpur", new PurpurCommand("purpur"));
        version = PurpurConfig.getInt("config-version", 33);
        PurpurConfig.set("config-version", 33);
        PurpurConfig.readConfig(PurpurConfig.class, null);
    }

    protected static void log(String s) {
        if (verbose) {
            PurpurConfig.log(Level.INFO, s);
        }
    }

    protected static void log(Level level, String s) {
        Bukkit.getLogger().log(level, s);
    }

    public static void registerCommands() {
        for (Map.Entry<String, Command> entry : commands.entrySet()) {
            MinecraftServer.getServer().server.getCommandMap().register(entry.getKey(), "Purpur", entry.getValue());
        }
    }

    static void readConfig(Class<?> clazz, Object instance) {
        for (Method method : clazz.getDeclaredMethods()) {
            if (!Modifier.isPrivate(method.getModifiers()) || method.getParameterTypes().length != 0 || method.getReturnType() != Void.TYPE) continue;
            try {
                method.setAccessible(true);
                method.invoke(instance, new Object[0]);
            }
            catch (InvocationTargetException ex) {
                throw Throwables.propagate(ex.getCause());
            }
            catch (Exception ex) {
                Bukkit.getLogger().log(Level.SEVERE, "Error invoking " + String.valueOf(method), ex);
            }
        }
        try {
            config.save(CONFIG_FILE);
        }
        catch (IOException ex) {
            Bukkit.getLogger().log(Level.SEVERE, "Could not save " + String.valueOf(CONFIG_FILE), ex);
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
        }
        return PurpurConfig.toMap(config.getConfigurationSection(path));
    }

    private static Map<String, Object> toMap(ConfigurationSection section) {
        ImmutableMap.Builder<String, Map<String, Object>> builder = ImmutableMap.builder();
        if (section != null) {
            for (String key : section.getKeys(false)) {
                Map<String, Object> map;
                Map<String, Object> obj = section.get(key);
                if (obj == null) continue;
                if (obj instanceof ConfigurationSection) {
                    ConfigurationSection val = (ConfigurationSection)((Object)obj);
                    map = PurpurConfig.toMap(val);
                } else {
                    map = obj;
                }
                builder.put(key, map);
            }
        }
        return builder.build();
    }

    private static void useAlternateKeepAlive() {
        useAlternateKeepAlive = PurpurConfig.getBoolean("settings.use-alternate-keepalive", useAlternateKeepAlive);
    }

    private static void blockSettings() {
        boolean oldValue;
        if (version < 3) {
            oldValue = PurpurConfig.getBoolean("settings.barrel.packed-barrels", true);
            PurpurConfig.set("settings.blocks.barrel.six-rows", oldValue);
            PurpurConfig.set("settings.packed-barrels", null);
            oldValue = PurpurConfig.getBoolean("settings.large-ender-chests", true);
            PurpurConfig.set("settings.blocks.ender_chest.six-rows", oldValue);
            PurpurConfig.set("settings.large-ender-chests", null);
        }
        if (version < 20) {
            oldValue = PurpurConfig.getBoolean("settings.blocks.barrel.six-rows", false);
            PurpurConfig.set("settings.blocks.barrel.rows", oldValue ? 6 : 3);
            PurpurConfig.set("settings.blocks.barrel.six-rows", null);
        }
        if ((barrelRows = PurpurConfig.getInt("settings.blocks.barrel.rows", barrelRows)) < 1 || barrelRows > 6) {
            Bukkit.getLogger().severe("settings.blocks.barrel.rows must be 1-6, resetting to default");
            barrelRows = 3;
        }
        computedBarrelRows = switch (barrelRows) {
            case 6 -> 54;
            case 5 -> 45;
            case 4 -> 36;
            case 2 -> 18;
            case 1 -> 9;
            default -> 27;
        };
        InventoryType.BARREL.setDefaultSize(computedBarrelRows);
        enderChestSixRows = PurpurConfig.getBoolean("settings.blocks.ender_chest.six-rows", enderChestSixRows);
        InventoryType.ENDER_CHEST.setDefaultSize(enderChestSixRows ? 54 : 27);
        enderChestPermissionRows = PurpurConfig.getBoolean("settings.blocks.ender_chest.use-permissions-for-rows", enderChestPermissionRows);
    }

    private static void commandSettings() {
        ramCommandOutput = PurpurConfig.getString("settings.messages.ram-command-output", ramCommandOutput);
        rambarCommandOutput = PurpurConfig.getString("settings.messages.rambar-command-output", rambarCommandOutput);
        commandRamBarTitle = PurpurConfig.getString("settings.command.rambar.title", commandRamBarTitle);
        commandRamBarProgressOverlay = BossBar.Overlay.valueOf(PurpurConfig.getString("settings.command.rambar.overlay", commandRamBarProgressOverlay.name()));
        commandRamBarProgressColorGood = BossBar.Color.valueOf(PurpurConfig.getString("settings.command.rambar.progress-color.good", commandRamBarProgressColorGood.name()));
        commandRamBarProgressColorMedium = BossBar.Color.valueOf(PurpurConfig.getString("settings.command.rambar.progress-color.medium", commandRamBarProgressColorMedium.name()));
        commandRamBarProgressColorLow = BossBar.Color.valueOf(PurpurConfig.getString("settings.command.rambar.progress-color.low", commandRamBarProgressColorLow.name()));
        commandRamBarTextColorGood = PurpurConfig.getString("settings.command.rambar.text-color.good", commandRamBarTextColorGood);
        commandRamBarTextColorMedium = PurpurConfig.getString("settings.command.rambar.text-color.medium", commandRamBarTextColorMedium);
        commandRamBarTextColorLow = PurpurConfig.getString("settings.command.rambar.text-color.low", commandRamBarTextColorLow);
        commandRamBarTickInterval = PurpurConfig.getInt("settings.command.rambar.tick-interval", commandRamBarTickInterval);
        tpsbarCommandOutput = PurpurConfig.getString("settings.messages.tpsbar-command-output", tpsbarCommandOutput);
        commandTPSBarTitle = PurpurConfig.getString("settings.command.tpsbar.title", commandTPSBarTitle);
        commandTPSBarProgressOverlay = BossBar.Overlay.valueOf(PurpurConfig.getString("settings.command.tpsbar.overlay", commandTPSBarProgressOverlay.name()));
        commandTPSBarProgressFillMode = TPSBarTask.FillMode.valueOf(PurpurConfig.getString("settings.command.tpsbar.fill-mode", commandTPSBarProgressFillMode.name()));
        commandTPSBarProgressColorGood = BossBar.Color.valueOf(PurpurConfig.getString("settings.command.tpsbar.progress-color.good", commandTPSBarProgressColorGood.name()));
        commandTPSBarProgressColorMedium = BossBar.Color.valueOf(PurpurConfig.getString("settings.command.tpsbar.progress-color.medium", commandTPSBarProgressColorMedium.name()));
        commandTPSBarProgressColorLow = BossBar.Color.valueOf(PurpurConfig.getString("settings.command.tpsbar.progress-color.low", commandTPSBarProgressColorLow.name()));
        commandTPSBarTextColorGood = PurpurConfig.getString("settings.command.tpsbar.text-color.good", commandTPSBarTextColorGood);
        commandTPSBarTextColorMedium = PurpurConfig.getString("settings.command.tpsbar.text-color.medium", commandTPSBarTextColorMedium);
        commandTPSBarTextColorLow = PurpurConfig.getString("settings.command.tpsbar.text-color.low", commandTPSBarTextColorLow);
        commandTPSBarTickInterval = PurpurConfig.getInt("settings.command.tpsbar.tick-interval", commandTPSBarTickInterval);
    }

    static {
        useAlternateKeepAlive = false;
        barrelRows = 3;
        enderChestSixRows = false;
        enderChestPermissionRows = false;
        ramCommandOutput = "<green>Ram Usage: <used>/<xmx> (<percent>)";
        rambarCommandOutput = "<green>Rambar toggled <onoff> for <target>";
        commandRamBarTitle = "<gray>Ram<yellow>:</yellow> <used>/<xmx> (<percent>)";
        commandRamBarProgressOverlay = BossBar.Overlay.NOTCHED_20;
        commandRamBarProgressColorGood = BossBar.Color.GREEN;
        commandRamBarProgressColorMedium = BossBar.Color.YELLOW;
        commandRamBarProgressColorLow = BossBar.Color.RED;
        commandRamBarTextColorGood = "<gradient:#55ff55:#00aa00><text></gradient>";
        commandRamBarTextColorMedium = "<gradient:#ffff55:#ffaa00><text></gradient>";
        commandRamBarTextColorLow = "<gradient:#ff5555:#aa0000><text></gradient>";
        commandRamBarTickInterval = 20;
        tpsbarCommandOutput = "<green>Tpsbar toggled <onoff> for <target>";
        commandTPSBarTitle = "<gray>TPS<yellow>:</yellow> <tps> MSPT<yellow>:</yellow> <mspt> Ping<yellow>:</yellow> <ping>ms";
        commandTPSBarProgressOverlay = BossBar.Overlay.NOTCHED_20;
        commandTPSBarProgressFillMode = TPSBarTask.FillMode.MSPT;
        commandTPSBarProgressColorGood = BossBar.Color.GREEN;
        commandTPSBarProgressColorMedium = BossBar.Color.YELLOW;
        commandTPSBarProgressColorLow = BossBar.Color.RED;
        commandTPSBarTextColorGood = "<gradient:#55ff55:#00aa00><text></gradient>";
        commandTPSBarTextColorMedium = "<gradient:#ffff55:#ffaa00><text></gradient>";
        commandTPSBarTextColorLow = "<gradient:#ff5555:#aa0000><text></gradient>";
        commandTPSBarTickInterval = 20;
    }
}

