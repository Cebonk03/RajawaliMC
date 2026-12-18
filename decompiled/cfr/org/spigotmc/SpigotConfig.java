/*
 * Decompiled with CFR 0.152.
 */
package org.spigotmc;

import com.google.common.base.Throwables;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.core.LoggerContext;
import org.apache.logging.log4j.core.config.Configuration;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.spigotmc.RestartCommand;
import org.spigotmc.SpigotCommand;
import org.spigotmc.TicksPerSecondCommand;

public class SpigotConfig {
    private static File CONFIG_FILE;
    private static final String HEADER = "This is the Spigot configuration file for Paper.\nAs you can see, there's tons to configure. Some options may impact gameplay, so use\nwith caution, and make sure you know what each option does before configuring.\n\nIf you need help with the configuration or have any questions related to Paper,\njoin us in our Discord or check the docs page.\n\nFile Reference: https://docs.papermc.io/paper/reference/spigot-configuration/\nDocs: https://docs.papermc.io/\nDiscord: https://discord.gg/papermc\nWebsite: https://papermc.io/\n";
    public static YamlConfiguration config;
    static int version;
    static Map<String, Command> commands;
    public static boolean logCommands;
    public static int tabComplete;
    public static boolean sendNamespaced;
    public static String whitelistMessage;
    public static String unknownCommandMessage;
    public static String serverFullMessage;
    public static String outdatedClientMessage;
    public static String outdatedServerMessage;
    public static int timeoutTime;
    public static boolean restartOnCrash;
    public static String restartScript;
    public static String restartMessage;
    public static boolean bungee;
    public static boolean disableStatSaving;
    public static Map<Identifier, Integer> forcedStats;
    public static int playerSample;
    public static int playerShuffle;
    public static boolean enableSpamExclusions;
    public static List<String> spamExclusions;
    public static boolean silentCommandBlocks;
    public static Set<String> replaceCommands;
    public static int userCacheCap;
    public static boolean saveUserCacheOnStopOnly;
    public static double movedWronglyThreshold;
    public static double movedTooQuicklyMultiplier;
    public static double maxAbsorption;
    public static double maxHealth;
    public static double movementSpeed;
    public static double attackDamage;
    public static boolean debug;
    public static boolean disableAdvancementSaving;
    public static List<String> disabledAdvancements;
    public static boolean logVillagerDeaths;
    public static boolean logNamedDeaths;
    public static boolean disablePlayerDataSaving;
    public static boolean belowZeroGenerationInExistingChunks;
    private static transient /* synthetic */ String SwIeCHEpFm = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void init(File configFile) {
        CONFIG_FILE = configFile;
        config = new YamlConfiguration();
        try {
            config.load(CONFIG_FILE);
        }
        catch (IOException iOException) {
        }
        catch (InvalidConfigurationException ex) {
            Bukkit.getLogger().log(java.util.logging.Level.SEVERE, "Could not load spigot.yml, please correct your syntax errors", ex);
            throw Throwables.propagate(ex);
        }
        config.options().header(HEADER);
        config.options().copyDefaults(true);
        commands = new HashMap<String, Command>();
        commands.put("spigot", new SpigotCommand("spigot"));
        version = SpigotConfig.getInt("config-version", 12);
        SpigotConfig.set("config-version", 12);
        SpigotConfig.readConfig(SpigotConfig.class, null);
    }

    public static void registerCommands() {
        for (Map.Entry<String, Command> entry : commands.entrySet()) {
            MinecraftServer.getServer().server.getCommandMap().register(entry.getKey(), "Spigot", entry.getValue());
        }
    }

    public static void readConfig(Class<?> clazz, Object instance) {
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
                Bukkit.getLogger().log(java.util.logging.Level.SEVERE, "Error invoking " + String.valueOf(method), ex);
            }
        }
        try {
            config.save(CONFIG_FILE);
        }
        catch (IOException ex) {
            Bukkit.getLogger().log(java.util.logging.Level.SEVERE, "Could not save " + String.valueOf(CONFIG_FILE), ex);
        }
    }

    private static void set(String path, Object val) {
        config.set(path, val);
    }

    private static boolean getBoolean(String path, boolean def) {
        config.addDefault(path, def);
        return config.getBoolean(path, config.getBoolean(path));
    }

    private static int getInt(String path, int def) {
        config.addDefault(path, def);
        return config.getInt(path, config.getInt(path));
    }

    private static <T> List getList(String path, T def) {
        config.addDefault(path, def);
        return config.getList(path, config.getList(path));
    }

    private static String getString(String path, String def) {
        config.addDefault(path, def);
        return config.getString(path, config.getString(path));
    }

    private static double getDouble(String path, double def) {
        config.addDefault(path, def);
        return config.getDouble(path, config.getDouble(path));
    }

    private static void logCommands() {
        logCommands = SpigotConfig.getBoolean("commands.log", true);
    }

    private static void tabComplete() {
        if (version < 6) {
            boolean oldValue = SpigotConfig.getBoolean("commands.tab-complete", true);
            if (oldValue) {
                SpigotConfig.set("commands.tab-complete", 0);
            } else {
                SpigotConfig.set("commands.tab-complete", -1);
            }
        }
        tabComplete = SpigotConfig.getInt("commands.tab-complete", 0);
        sendNamespaced = SpigotConfig.getBoolean("commands.send-namespaced", true);
    }

    private static String transform(String s) {
        return ChatColor.translateAlternateColorCodes('&', s).replaceAll("\\\\n", "\n");
    }

    private static void messages() {
        if (version < 8) {
            SpigotConfig.set("messages.outdated-client", outdatedClientMessage);
            SpigotConfig.set("messages.outdated-server", outdatedServerMessage);
        }
        whitelistMessage = SpigotConfig.transform(SpigotConfig.getString("messages.whitelist", "You are not whitelisted on this server!"));
        unknownCommandMessage = SpigotConfig.transform(SpigotConfig.getString("messages.unknown-command", "Unknown command. Type \"/help\" for help."));
        serverFullMessage = SpigotConfig.transform(SpigotConfig.getString("messages.server-full", "The server is full!"));
        outdatedClientMessage = SpigotConfig.transform(SpigotConfig.getString("messages.outdated-client", outdatedClientMessage));
        outdatedServerMessage = SpigotConfig.transform(SpigotConfig.getString("messages.outdated-server", outdatedServerMessage));
    }

    private static void watchdog() {
        timeoutTime = SpigotConfig.getInt("settings.timeout-time", timeoutTime);
        restartOnCrash = SpigotConfig.getBoolean("settings.restart-on-crash", restartOnCrash);
        restartScript = SpigotConfig.getString("settings.restart-script", restartScript);
        restartMessage = SpigotConfig.transform(SpigotConfig.getString("messages.restart", "Server is restarting"));
        commands.put("restart", new RestartCommand("restart"));
    }

    private static void bungee() {
        if (version < 4) {
            SpigotConfig.set("settings.bungeecord", false);
            System.out.println("Outdated config, disabling BungeeCord support!");
        }
        bungee = SpigotConfig.getBoolean("settings.bungeecord", false);
    }

    private static void nettyThreads() {
        int count = SpigotConfig.getInt("settings.netty-threads", 4);
        System.setProperty("io.netty.eventLoopThreads", Integer.toString(count));
        Bukkit.getLogger().log(java.util.logging.Level.INFO, "Using {0} threads for Netty based IO", count);
    }

    private static void stats() {
        disableStatSaving = SpigotConfig.getBoolean("stats.disable-saving", false);
        if (!config.contains("stats.forced-stats")) {
            config.createSection("stats.forced-stats");
        }
        ConfigurationSection section = config.getConfigurationSection("stats.forced-stats");
        for (String name : section.getKeys(true)) {
            if (!section.isInt(name)) continue;
            try {
                Identifier key = Identifier.parse(name);
                if (BuiltInRegistries.CUSTOM_STAT.get(key) == null) {
                    Bukkit.getLogger().log(java.util.logging.Level.WARNING, "Ignoring non existent stats.forced-stats " + name);
                    continue;
                }
                forcedStats.put(key, section.getInt(name));
            }
            catch (Exception ex) {
                Bukkit.getLogger().log(java.util.logging.Level.WARNING, "Ignoring invalid stats.forced-stats " + name);
            }
        }
    }

    private static void tpsCommand() {
        commands.put("tps", new TicksPerSecondCommand("tps"));
    }

    private static void playerSample() {
        playerSample = Math.max(SpigotConfig.getInt("settings.sample-count", 12), 0);
        Bukkit.getLogger().log(java.util.logging.Level.INFO, "Server Ping Player Sample Count: {0}", playerSample);
    }

    private static void playerShuffle() {
        playerShuffle = SpigotConfig.getInt("settings.player-shuffle", 0);
    }

    private static void spamExclusions() {
        spamExclusions = SpigotConfig.getList("commands.spam-exclusions", List.of("/skill"));
        Object enabled = config.get("commands.enable-spam-exclusions");
        if (enabled instanceof Boolean) {
            Boolean value = (Boolean)enabled;
            enableSpamExclusions = value;
        } else if (spamExclusions.size() == 1 && Objects.equals(spamExclusions.getFirst(), "/skill")) {
            enableSpamExclusions = false;
            SpigotConfig.set("commands.enable-spam-exclusions", false);
        } else {
            enableSpamExclusions = true;
            SpigotConfig.set("commands.enable-spam-exclusions", true);
        }
    }

    private static void silentCommandBlocks() {
        silentCommandBlocks = SpigotConfig.getBoolean("commands.silent-commandblock-console", false);
    }

    private static void replaceCommands() {
        if (config.contains("replace-commands")) {
            SpigotConfig.set("commands.replace-commands", config.getStringList("replace-commands"));
            config.set("replace-commands", null);
        }
        replaceCommands = new HashSet<String>(SpigotConfig.getList("commands.replace-commands", Arrays.asList("setblock", "summon", "testforblock", "tellraw")));
    }

    private static void userCacheCap() {
        userCacheCap = SpigotConfig.getInt("settings.user-cache-size", 1000);
    }

    private static void saveUserCacheOnStopOnly() {
        saveUserCacheOnStopOnly = SpigotConfig.getBoolean("settings.save-user-cache-on-stop-only", false);
    }

    private static void movedWronglyThreshold() {
        movedWronglyThreshold = SpigotConfig.getDouble("settings.moved-wrongly-threshold", 0.0625);
    }

    private static void movedTooQuicklyMultiplier() {
        movedTooQuicklyMultiplier = SpigotConfig.getDouble("settings.moved-too-quickly-multiplier", 10.0);
    }

    private static void attributeMaxes() {
        ((RangedAttribute)Attributes.MAX_ABSORPTION.value()).maxValue = maxAbsorption = SpigotConfig.getDouble("settings.attribute.maxAbsorption.max", maxAbsorption);
        ((RangedAttribute)Attributes.MAX_HEALTH.value()).maxValue = maxHealth = SpigotConfig.getDouble("settings.attribute.maxHealth.max", maxHealth);
        ((RangedAttribute)Attributes.MOVEMENT_SPEED.value()).maxValue = movementSpeed = SpigotConfig.getDouble("settings.attribute.movementSpeed.max", movementSpeed);
        ((RangedAttribute)Attributes.ATTACK_DAMAGE.value()).maxValue = attackDamage = SpigotConfig.getDouble("settings.attribute.attackDamage.max", attackDamage);
    }

    private static void debug() {
        debug = SpigotConfig.getBoolean("settings.debug", false);
        if (debug && !LogManager.getRootLogger().isTraceEnabled()) {
            LoggerContext ctx = (LoggerContext)LogManager.getContext(false);
            Configuration conf = ctx.getConfiguration();
            conf.getLoggerConfig("").setLevel(Level.ALL);
            ctx.updateLoggers(conf);
        }
        if (LogManager.getRootLogger().isTraceEnabled()) {
            Bukkit.getLogger().info("Debug logging is enabled");
        }
    }

    private static void disabledAdvancements() {
        disableAdvancementSaving = SpigotConfig.getBoolean("advancements.disable-saving", false);
        disabledAdvancements = SpigotConfig.getList("advancements.disabled", List.of("minecraft:story/disabled"));
    }

    private static void logDeaths() {
        logVillagerDeaths = SpigotConfig.getBoolean("settings.log-villager-deaths", true);
        logNamedDeaths = SpigotConfig.getBoolean("settings.log-named-deaths", true);
    }

    private static void disablePlayerDataSaving() {
        disablePlayerDataSaving = SpigotConfig.getBoolean("players.disable-saving", false);
    }

    private static void belowZeroGenerationInExistingChunks() {
        belowZeroGenerationInExistingChunks = SpigotConfig.getBoolean("world-settings.default.below-zero-generation-in-existing-chunks", true);
    }

    static {
        outdatedClientMessage = "Outdated client! Please use {0}";
        outdatedServerMessage = "Outdated server! I'm still on {0}";
        timeoutTime = 60;
        restartOnCrash = true;
        restartScript = "./start.sh";
        forcedStats = new HashMap<Identifier, Integer>();
        enableSpamExclusions = false;
        maxAbsorption = 2048.0;
        maxHealth = 1024.0;
        movementSpeed = 1024.0;
        attackDamage = 2048.0;
    }
}

