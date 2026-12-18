// 
// Decompiled by Procyon v0.6.0
// 

package co.aikar.timings;

import java.util.ArrayList;
import co.aikar.util.LoadingMap;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.plugin.java.PluginClassLoader;
import org.bukkit.Server;
import org.bukkit.plugin.Plugin;
import org.bukkit.command.Command;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import java.util.logging.Level;
import java.util.Iterator;
import org.bukkit.Bukkit;
import com.google.common.collect.EvictingQueue;
import java.util.List;
import java.util.Map;

@Deprecated(forRemoval = true)
public final class TimingsManager
{
    static final Map<TimingIdentifier, TimingHandler> TIMING_MAP;
    public static final FullServerTickHandler FULL_SERVER_TICK;
    public static final TimingHandler TIMINGS_TICK;
    public static final Timing PLUGIN_GROUP_HANDLER;
    public static String url;
    public static List<String> hiddenConfigs;
    public static boolean privacy;
    static final List<TimingHandler> HANDLERS;
    static final List<TimingHistory.MinuteReport> MINUTE_REPORTS;
    static EvictingQueue<TimingHistory> HISTORY;
    static long timingStart;
    static long historyStart;
    static boolean needsFullReset;
    static boolean needsRecheckEnabled;
    
    private TimingsManager() {
    }
    
    static void reset() {
        TimingsManager.needsFullReset = true;
    }
    
    static void tick() {
        if (Timings.timingsEnabled) {
            final boolean violated = TimingsManager.FULL_SERVER_TICK.isViolated();
            for (final TimingHandler handler : TimingsManager.HANDLERS) {
                if (handler.isSpecial()) {
                    continue;
                }
                handler.processTick(violated);
            }
            TimingHistory.playerTicks += Bukkit.getOnlinePlayers().size();
            ++TimingHistory.timedTicks;
        }
    }
    
    static void stopServer() {
        Timings.timingsEnabled = false;
        recheckEnabled();
    }
    
    static void recheckEnabled() {
        synchronized (TimingsManager.TIMING_MAP) {
            for (final TimingHandler timings : TimingsManager.TIMING_MAP.values()) {
                timings.checkEnabled();
            }
        }
        TimingsManager.needsRecheckEnabled = false;
    }
    
    static void resetTimings() {
        if (TimingsManager.needsFullReset) {
            synchronized (TimingsManager.TIMING_MAP) {
                for (final TimingHandler timings : TimingsManager.TIMING_MAP.values()) {
                    timings.reset(true);
                }
            }
            Bukkit.getLogger().log(Level.INFO, "Timings Reset");
            TimingsManager.HISTORY.clear();
            TimingsManager.needsFullReset = false;
            TimingsManager.needsRecheckEnabled = false;
            TimingsManager.timingStart = System.currentTimeMillis();
        }
        else {
            for (final TimingHandler timings2 : TimingsManager.HANDLERS) {
                timings2.reset(false);
            }
        }
        TimingsManager.HANDLERS.clear();
        TimingsManager.MINUTE_REPORTS.clear();
        TimingHistory.resetTicks(true);
        TimingsManager.historyStart = System.currentTimeMillis();
    }
    
    @NotNull
    static TimingHandler getHandler(@Nullable final String group, @NotNull final String name, @Nullable final Timing parent) {
        return TimingsManager.TIMING_MAP.get(new TimingIdentifier(group, name, parent));
    }
    
    @NotNull
    public static Timing getCommandTiming(@Nullable final String pluginName, @NotNull final Command command) {
        Plugin plugin = null;
        final Server server = Bukkit.getServer();
        if (server != null && pluginName != null && !"minecraft".equals(pluginName) && !"bukkit".equals(pluginName) && !"spigot".equalsIgnoreCase(pluginName) && !"paper".equals(pluginName)) {
            plugin = server.getPluginManager().getPlugin(pluginName);
        }
        if (plugin == null) {
            plugin = getPluginByClassloader(command.getClass());
        }
        if (plugin == null) {
            return Timings.ofSafe("Command: " + pluginName + ":" + command.getTimingName());
        }
        return Timings.ofSafe(plugin, "Command: " + pluginName + ":" + command.getTimingName());
    }
    
    @Nullable
    public static Plugin getPluginByClassloader(@Nullable final Class<?> clazz) {
        if (clazz == null) {
            return null;
        }
        final ClassLoader classLoader = clazz.getClassLoader();
        if (classLoader instanceof final PluginClassLoader pluginClassLoader) {
            return pluginClassLoader.getPlugin();
        }
        return null;
    }
    
    static {
        TIMING_MAP = LoadingMap.of((Map<TimingIdentifier, TimingHandler>)new ConcurrentHashMap<TimingIdentifier, TimingHandler>(4096, 0.5f), TimingHandler::new);
        FULL_SERVER_TICK = new FullServerTickHandler();
        TIMINGS_TICK = Timings.ofSafe("Timings Tick", TimingsManager.FULL_SERVER_TICK);
        PLUGIN_GROUP_HANDLER = Timings.ofSafe("Plugins");
        TimingsManager.url = "https://timings.aikar.co/";
        TimingsManager.hiddenConfigs = new ArrayList<String>();
        TimingsManager.privacy = false;
        HANDLERS = new ArrayList<TimingHandler>(1024);
        MINUTE_REPORTS = new ArrayList<TimingHistory.MinuteReport>(64);
        TimingsManager.HISTORY = EvictingQueue.create(12);
        TimingsManager.timingStart = 0L;
        TimingsManager.historyStart = 0L;
        TimingsManager.needsFullReset = false;
        TimingsManager.needsRecheckEnabled = false;
    }
}
