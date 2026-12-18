// 
// Decompiled by Procyon v0.6.0
// 

package co.aikar.timings;

import net.kyori.adventure.text.ComponentBuilder;
import com.google.common.collect.Lists;
import java.util.Queue;
import java.util.Collection;
import com.google.common.collect.EvictingQueue;
import java.util.logging.Level;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import com.google.common.base.Preconditions;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.plugin.Plugin;
import org.bukkit.command.CommandSender;
import java.util.List;

@Deprecated(forRemoval = true)
public final class Timings
{
    static final List<CommandSender> requestingReport;
    private static final int MAX_HISTORY_FRAMES = 12;
    public static final Timing NULL_HANDLER;
    static boolean timingsEnabled;
    static boolean verboseEnabled;
    private static int historyInterval;
    private static int historyLength;
    private static boolean warnedAboutDeprecationOnEnable;
    
    private Timings() {
    }
    
    @NotNull
    public static Timing of(@NotNull final Plugin plugin, @NotNull final String name) {
        Timing pluginHandler = null;
        if (plugin != null) {
            pluginHandler = ofSafe(plugin.getName(), "Combined Total", TimingsManager.PLUGIN_GROUP_HANDLER);
        }
        return of(plugin, name, pluginHandler);
    }
    
    @NotNull
    public static Timing of(@NotNull final Plugin plugin, @NotNull final String name, @Nullable final Timing groupHandler) {
        Preconditions.checkNotNull(plugin, (Object)"Plugin can not be null");
        Bukkit.getLogger().warning(String.format("Plugin '%s' is creating timing '%s' - this is deprecated behavior, please report it to the authors: %s", plugin.getName(), name, String.join(", ", plugin.getDescription().getAuthors())));
        return TimingsManager.getHandler(plugin.getName(), name, groupHandler);
    }
    
    @NotNull
    public static Timing ofStart(@NotNull final Plugin plugin, @NotNull final String name) {
        return ofStart(plugin, name, null);
    }
    
    @NotNull
    public static Timing ofStart(@NotNull final Plugin plugin, @NotNull final String name, @Nullable final Timing groupHandler) {
        final Timing timing = of(plugin, name, groupHandler);
        timing.startTiming();
        return timing;
    }
    
    public static boolean isTimingsEnabled() {
        return Timings.timingsEnabled;
    }
    
    public static void setTimingsEnabled(final boolean enabled) {
        if (enabled && !Timings.warnedAboutDeprecationOnEnable) {
            Bukkit.getLogger().severe(PlainTextComponentSerializer.plainText().serialize(deprecationMessage()));
            Timings.warnedAboutDeprecationOnEnable = true;
        }
    }
    
    public static Component deprecationMessage() {
        return ((ComponentBuilder<Component, B>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)Component.text()).color(TextColor.color(16763194))).append(Component.text("[!] The timings profiler is in no-op mode and will be fully removed in a later update."))).append(Component.newline())).append(Component.text("    We recommend migrating to the spark profiler."))).append(Component.newline())).append(Component.text("    For more information please visit: ").append(((ComponentBuilder<C, ComponentBuilder<?, ?>>)Component.text().content("https://github.com/PaperMC/Paper/discussions/10565")).clickEvent(ClickEvent.openUrl("https://github.com/PaperMC/Paper/discussions/10565"))))).build();
    }
    
    public static boolean isVerboseTimingsEnabled() {
        return Timings.verboseEnabled;
    }
    
    public static void setVerboseTimingsEnabled(final boolean enabled) {
        Timings.verboseEnabled = enabled;
        TimingsManager.needsRecheckEnabled = true;
    }
    
    public static int getHistoryInterval() {
        return Timings.historyInterval;
    }
    
    public static void setHistoryInterval(final int interval) {
        Timings.historyInterval = Math.max(1200, interval);
        if (Timings.historyLength != -1) {
            setHistoryLength(Timings.historyLength);
        }
    }
    
    public static int getHistoryLength() {
        return Timings.historyLength;
    }
    
    public static void setHistoryLength(final int length) {
        int maxLength = Timings.historyInterval * 12;
        if (System.getProperty("timings.bypassMax") != null) {
            maxLength = Integer.MAX_VALUE;
        }
        Timings.historyLength = Math.max(Math.min(maxLength, length), Timings.historyInterval);
        final Queue<TimingHistory> oldQueue = TimingsManager.HISTORY;
        final int frames = getHistoryLength() / getHistoryInterval();
        if (length > maxLength) {
            Bukkit.getLogger().log(Level.WARNING, "Timings Length too high. Requested " + length + ", max is " + maxLength + ". To get longer history, you must increase your interval. Set Interval to " + Math.ceil(length / 12) + " to achieve this length.");
        }
        (TimingsManager.HISTORY = EvictingQueue.create(frames)).addAll(oldQueue);
    }
    
    public static void reset() {
        TimingsManager.reset();
    }
    
    public static void generateReport(@Nullable CommandSender sender) {
        if (sender == null) {
            sender = Bukkit.getConsoleSender();
        }
        Timings.requestingReport.add(sender);
    }
    
    public static void generateReport(@NotNull final TimingsReportListener sender) {
        Preconditions.checkNotNull(sender);
        Timings.requestingReport.add(sender);
    }
    
    @NotNull
    static TimingHandler ofSafe(@NotNull final String name) {
        return ofSafe(null, name, null);
    }
    
    @NotNull
    static Timing ofSafe(@Nullable final Plugin plugin, @NotNull final String name) {
        Timing pluginHandler = null;
        if (plugin != null) {
            pluginHandler = ofSafe(plugin.getName(), "Combined Total", TimingsManager.PLUGIN_GROUP_HANDLER);
        }
        return ofSafe((plugin != null) ? plugin.getName() : "Minecraft - Invalid Plugin", name, pluginHandler);
    }
    
    @NotNull
    static TimingHandler ofSafe(@NotNull final String name, @Nullable final Timing groupHandler) {
        return ofSafe(null, name, groupHandler);
    }
    
    @NotNull
    static TimingHandler ofSafe(@Nullable final String groupName, @NotNull final String name, @Nullable final Timing groupHandler) {
        return TimingsManager.getHandler(groupName, name, groupHandler);
    }
    
    static {
        requestingReport = Lists.newArrayList();
        NULL_HANDLER = new NullTimingHandler();
        Timings.timingsEnabled = false;
        Timings.verboseEnabled = false;
        Timings.historyInterval = -1;
        Timings.historyLength = -1;
    }
}
