// 
// Decompiled by Procyon v0.6.0
// 

package org.spigotmc;

import org.apache.logging.log4j.core.config.Configuration;
import org.apache.logging.log4j.core.LoggerContext;
import org.apache.logging.log4j.LogManager;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import java.util.Collection;
import java.util.HashSet;
import java.util.Arrays;
import java.util.Objects;
import org.bukkit.configuration.ConfigurationSection;
import net.minecraft.core.registries.BuiltInRegistries;
import org.bukkit.ChatColor;
import java.lang.reflect.Method;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Modifier;
import java.util.Iterator;
import net.minecraft.server.MinecraftServer;
import java.util.HashMap;
import org.bukkit.configuration.InvalidConfigurationException;
import com.google.common.base.Throwables;
import java.util.logging.Level;
import org.bukkit.Bukkit;
import java.io.IOException;
import java.util.Set;
import java.util.List;
import net.minecraft.resources.Identifier;
import org.bukkit.command.Command;
import java.util.Map;
import org.bukkit.configuration.file.YamlConfiguration;
import java.io.File;

public class SpigotConfig
{
    private static File CONFIG_FILE;
    private static final String HEADER = """
                                         This is the Spigot configuration file for Paper.
                                         As you can see, there's tons to configure. Some options may impact gameplay, so use
                                         with caution, and make sure you know what each option does before configuring.
                                         
                                         If you need help with the configuration or have any questions related to Paper,
                                         join us in our Discord or check the docs page.
                                         
                                         File Reference: https://docs.papermc.io/paper/reference/spigot-configuration/
                                         Docs: https://docs.papermc.io/
                                         Discord: https://discord.gg/papermc
                                         Website: https://papermc.io/
                                         """;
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
    
    public static void init(final File configFile) {
        SpigotConfig.CONFIG_FILE = configFile;
        SpigotConfig.config = new YamlConfiguration();
        try {
            SpigotConfig.config.load(SpigotConfig.CONFIG_FILE);
        }
        catch (final IOException ex2) {}
        catch (final InvalidConfigurationException ex) {
            Bukkit.getLogger().log(Level.SEVERE, "Could not load spigot.yml, please correct your syntax errors", ex);
            throw Throwables.propagate((Throwable)ex);
        }
        SpigotConfig.config.options().header("""
                                             This is the Spigot configuration file for Paper.
                                             As you can see, there's tons to configure. Some options may impact gameplay, so use
                                             with caution, and make sure you know what each option does before configuring.
                                             
                                             If you need help with the configuration or have any questions related to Paper,
                                             join us in our Discord or check the docs page.
                                             
                                             File Reference: https://docs.papermc.io/paper/reference/spigot-configuration/
                                             Docs: https://docs.papermc.io/
                                             Discord: https://discord.gg/papermc
                                             Website: https://papermc.io/
                                             """);
        SpigotConfig.config.options().copyDefaults(true);
        (SpigotConfig.commands = new HashMap<String, Command>()).put("spigot", new SpigotCommand("spigot"));
        SpigotConfig.version = getInt("config-version", 12);
        set("config-version", 12);
        readConfig(SpigotConfig.class, null);
    }
    
    public static void registerCommands() {
        for (final Map.Entry<String, Command> entry : SpigotConfig.commands.entrySet()) {
            MinecraftServer.getServer().server.getCommandMap().register(entry.getKey(), "Spigot", entry.getValue());
        }
    }
    
    public static void readConfig(final Class<?> clazz, final Object instance) {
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
            SpigotConfig.config.save(SpigotConfig.CONFIG_FILE);
        }
        catch (final IOException ex3) {
            Bukkit.getLogger().log(Level.SEVERE, "Could not save " + String.valueOf(SpigotConfig.CONFIG_FILE), (Throwable)ex3);
        }
    }
    
    private static void set(final String path, final Object val) {
        SpigotConfig.config.set(path, val);
    }
    
    private static boolean getBoolean(final String path, final boolean def) {
        SpigotConfig.config.addDefault(path, def);
        return SpigotConfig.config.getBoolean(path, SpigotConfig.config.getBoolean(path));
    }
    
    private static int getInt(final String path, final int def) {
        SpigotConfig.config.addDefault(path, def);
        return SpigotConfig.config.getInt(path, SpigotConfig.config.getInt(path));
    }
    
    private static <T> List getList(final String path, final T def) {
        SpigotConfig.config.addDefault(path, def);
        return SpigotConfig.config.getList(path, SpigotConfig.config.getList(path));
    }
    
    private static String getString(final String path, final String def) {
        SpigotConfig.config.addDefault(path, def);
        return SpigotConfig.config.getString(path, SpigotConfig.config.getString(path));
    }
    
    private static double getDouble(final String path, final double def) {
        SpigotConfig.config.addDefault(path, def);
        return SpigotConfig.config.getDouble(path, SpigotConfig.config.getDouble(path));
    }
    
    private static void logCommands() {
        SpigotConfig.logCommands = getBoolean("commands.log", true);
    }
    
    private static void tabComplete() {
        if (SpigotConfig.version < 6) {
            final boolean oldValue = getBoolean("commands.tab-complete", true);
            if (oldValue) {
                set("commands.tab-complete", 0);
            }
            else {
                set("commands.tab-complete", -1);
            }
        }
        SpigotConfig.tabComplete = getInt("commands.tab-complete", 0);
        SpigotConfig.sendNamespaced = getBoolean("commands.send-namespaced", true);
    }
    
    private static String transform(final String s) {
        return ChatColor.translateAlternateColorCodes('&', s).replaceAll("\\\\n", "\n");
    }
    
    private static void messages() {
        if (SpigotConfig.version < 8) {
            set("messages.outdated-client", SpigotConfig.outdatedClientMessage);
            set("messages.outdated-server", SpigotConfig.outdatedServerMessage);
        }
        SpigotConfig.whitelistMessage = transform(getString("messages.whitelist", "You are not whitelisted on this server!"));
        SpigotConfig.unknownCommandMessage = transform(getString("messages.unknown-command", "Unknown command. Type \"/help\" for help."));
        SpigotConfig.serverFullMessage = transform(getString("messages.server-full", "The server is full!"));
        SpigotConfig.outdatedClientMessage = transform(getString("messages.outdated-client", SpigotConfig.outdatedClientMessage));
        SpigotConfig.outdatedServerMessage = transform(getString("messages.outdated-server", SpigotConfig.outdatedServerMessage));
    }
    
    private static void watchdog() {
        SpigotConfig.timeoutTime = getInt("settings.timeout-time", SpigotConfig.timeoutTime);
        SpigotConfig.restartOnCrash = getBoolean("settings.restart-on-crash", SpigotConfig.restartOnCrash);
        SpigotConfig.restartScript = getString("settings.restart-script", SpigotConfig.restartScript);
        SpigotConfig.restartMessage = transform(getString("messages.restart", "Server is restarting"));
        SpigotConfig.commands.put("restart", new RestartCommand("restart"));
    }
    
    private static void bungee() {
        if (SpigotConfig.version < 4) {
            set("settings.bungeecord", false);
            System.out.println("Outdated config, disabling BungeeCord support!");
        }
        SpigotConfig.bungee = getBoolean("settings.bungeecord", false);
    }
    
    private static void nettyThreads() {
        final int count = getInt("settings.netty-threads", 4);
        System.setProperty("io.netty.eventLoopThreads", Integer.toString(count));
        Bukkit.getLogger().log(Level.INFO, "Using {0} threads for Netty based IO", count);
    }
    
    private static void stats() {
        SpigotConfig.disableStatSaving = getBoolean("stats.disable-saving", false);
        if (!SpigotConfig.config.contains("stats.forced-stats")) {
            SpigotConfig.config.createSection("stats.forced-stats");
        }
        final ConfigurationSection section = SpigotConfig.config.getConfigurationSection("stats.forced-stats");
        for (String name : section.getKeys(true)) {
            if (section.isInt(name)) {
                try {
                    final Identifier key = Identifier.parse(name);
                    if (BuiltInRegistries.CUSTOM_STAT.get(key) == null) {
                        Bukkit.getLogger().log(Level.WARNING, "Ignoring non existent stats.forced-stats " + name);
                    }
                    else {
                        SpigotConfig.forcedStats.put(key, section.getInt(name));
                    }
                }
                catch (final Exception ex) {
                    Bukkit.getLogger().log(Level.WARNING, "Ignoring invalid stats.forced-stats " + name);
                }
            }
        }
    }
    
    private static void tpsCommand() {
        SpigotConfig.commands.put("tps", new TicksPerSecondCommand("tps"));
    }
    
    private static void playerSample() {
        SpigotConfig.playerSample = Math.max(getInt("settings.sample-count", 12), 0);
        Bukkit.getLogger().log(Level.INFO, "Server Ping Player Sample Count: {0}", SpigotConfig.playerSample);
    }
    
    private static void playerShuffle() {
        SpigotConfig.playerShuffle = getInt("settings.player-shuffle", 0);
    }
    
    private static void spamExclusions() {
        SpigotConfig.spamExclusions = getList("commands.spam-exclusions", List.of("/skill"));
        final Object enabled = SpigotConfig.config.get("commands.enable-spam-exclusions");
        if (enabled instanceof final Boolean value) {
            SpigotConfig.enableSpamExclusions = value;
        }
        else if (SpigotConfig.spamExclusions.size() == 1 && Objects.equals(SpigotConfig.spamExclusions.getFirst(), "/skill")) {
            SpigotConfig.enableSpamExclusions = false;
            set("commands.enable-spam-exclusions", false);
        }
        else {
            SpigotConfig.enableSpamExclusions = true;
            set("commands.enable-spam-exclusions", true);
        }
    }
    
    private static void silentCommandBlocks() {
        SpigotConfig.silentCommandBlocks = getBoolean("commands.silent-commandblock-console", false);
    }
    
    private static void replaceCommands() {
        if (SpigotConfig.config.contains("replace-commands")) {
            set("commands.replace-commands", SpigotConfig.config.getStringList("replace-commands"));
            SpigotConfig.config.set("replace-commands", null);
        }
        SpigotConfig.replaceCommands = new HashSet<String>(getList("commands.replace-commands", Arrays.asList("setblock", "summon", "testforblock", "tellraw")));
    }
    
    private static void userCacheCap() {
        SpigotConfig.userCacheCap = getInt("settings.user-cache-size", 1000);
    }
    
    private static void saveUserCacheOnStopOnly() {
        SpigotConfig.saveUserCacheOnStopOnly = getBoolean("settings.save-user-cache-on-stop-only", false);
    }
    
    private static void movedWronglyThreshold() {
        SpigotConfig.movedWronglyThreshold = getDouble("settings.moved-wrongly-threshold", 0.0625);
    }
    
    private static void movedTooQuicklyMultiplier() {
        SpigotConfig.movedTooQuicklyMultiplier = getDouble("settings.moved-too-quickly-multiplier", 10.0);
    }
    
    private static void attributeMaxes() {
        SpigotConfig.maxAbsorption = getDouble("settings.attribute.maxAbsorption.max", SpigotConfig.maxAbsorption);
        Attributes.MAX_ABSORPTION.value().maxValue = SpigotConfig.maxAbsorption;
        SpigotConfig.maxHealth = getDouble("settings.attribute.maxHealth.max", SpigotConfig.maxHealth);
        Attributes.MAX_HEALTH.value().maxValue = SpigotConfig.maxHealth;
        SpigotConfig.movementSpeed = getDouble("settings.attribute.movementSpeed.max", SpigotConfig.movementSpeed);
        Attributes.MOVEMENT_SPEED.value().maxValue = SpigotConfig.movementSpeed;
        SpigotConfig.attackDamage = getDouble("settings.attribute.attackDamage.max", SpigotConfig.attackDamage);
        Attributes.ATTACK_DAMAGE.value().maxValue = SpigotConfig.attackDamage;
    }
    
    private static void debug() {
        SpigotConfig.debug = getBoolean("settings.debug", false);
        if (SpigotConfig.debug && !LogManager.getRootLogger().isTraceEnabled()) {
            final LoggerContext ctx = (LoggerContext)LogManager.getContext(false);
            final Configuration conf = ctx.getConfiguration();
            conf.getLoggerConfig("").setLevel(org.apache.logging.log4j.Level.ALL);
            ctx.updateLoggers(conf);
        }
        if (LogManager.getRootLogger().isTraceEnabled()) {
            Bukkit.getLogger().info("Debug logging is enabled");
        }
    }
    
    private static void disabledAdvancements() {
        SpigotConfig.disableAdvancementSaving = getBoolean("advancements.disable-saving", false);
        SpigotConfig.disabledAdvancements = getList("advancements.disabled", List.of("minecraft:story/disabled"));
    }
    
    private static void logDeaths() {
        SpigotConfig.logVillagerDeaths = getBoolean("settings.log-villager-deaths", true);
        SpigotConfig.logNamedDeaths = getBoolean("settings.log-named-deaths", true);
    }
    
    private static void disablePlayerDataSaving() {
        SpigotConfig.disablePlayerDataSaving = getBoolean("players.disable-saving", false);
    }
    
    private static void belowZeroGenerationInExistingChunks() {
        SpigotConfig.belowZeroGenerationInExistingChunks = getBoolean("world-settings.default.below-zero-generation-in-existing-chunks", true);
    }
    
    static {
        SpigotConfig.outdatedClientMessage = "Outdated client! Please use {0}";
        SpigotConfig.outdatedServerMessage = "Outdated server! I'm still on {0}";
        SpigotConfig.timeoutTime = 60;
        SpigotConfig.restartOnCrash = true;
        SpigotConfig.restartScript = "./start.sh";
        SpigotConfig.forcedStats = new HashMap<Identifier, Integer>();
        SpigotConfig.enableSpamExclusions = false;
        SpigotConfig.maxAbsorption = 2048.0;
        SpigotConfig.maxHealth = 1024.0;
        SpigotConfig.movementSpeed = 1024.0;
        SpigotConfig.attackDamage = 2048.0;
    }
}
