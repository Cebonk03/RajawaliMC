// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.command;

import net.kyori.adventure.text.ComponentBuilder;
import ca.spottedleaf.moonrise.common.time.TickTime;
import ca.spottedleaf.moonrise.common.time.TickData;
import java.util.Arrays;
import net.minecraft.server.level.ServerLevel;
import net.kyori.adventure.text.ComponentLike;
import com.universeprojects.config.UniverseConfig;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.TextComponent;
import java.util.Collection;
import java.util.ArrayList;
import net.minecraft.server.MinecraftServer;
import java.util.Collections;
import java.util.List;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import net.kyori.adventure.text.Component;
import java.text.DecimalFormat;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;
import org.bukkit.command.Command;

@DefaultQualifier(NonNull.class)
public final class MSPTCommand extends Command
{
    private static final ThreadLocal<DecimalFormat> ONE_DECIMAL_PLACES;
    private static final Component SLASH;
    
    public MSPTCommand(final String name) {
        super(name);
        this.description = "View server tick times";
        this.usageMessage = "/mspt";
        this.setPermission("bukkit.command.mspt");
    }
    
    @Override
    public List<String> tabComplete(final CommandSender sender, final String alias, final String[] args, final Location location) throws IllegalArgumentException {
        return Collections.emptyList();
    }
    
    @Override
    public boolean execute(final CommandSender sender, final String commandLabel, final String[] args) {
        if (!this.testPermission(sender)) {
            return true;
        }
        final MinecraftServer server = MinecraftServer.getServer();
        final List<Component> times = new ArrayList<Component>();
        times.addAll(eval(server.tickTimes5s));
        times.addAll(eval(server.tickTimes10s));
        times.addAll(eval(server.tickTimes1m));
        sender.sendMessage(((ComponentBuilder<C, ComponentLike>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)Component.text().content("Server tick times ")).color((TextColor)NamedTextColor.GOLD)).append(((ComponentBuilder<C, ComponentBuilder<?, ?>>)((ComponentBuilder<C, TextComponent.Builder>)Component.text()).color((TextColor)NamedTextColor.YELLOW)).append(Component.text("("), Component.text("avg", NamedTextColor.GRAY), Component.text("/"), Component.text("min", NamedTextColor.GRAY), Component.text("/"), Component.text("max", NamedTextColor.GRAY), Component.text(")")))).append(Component.text(" from last 5s"), Component.text(",", NamedTextColor.GRAY), Component.text(" 10s"), Component.text(",", NamedTextColor.GRAY), Component.text(" 1m"), Component.text(":", NamedTextColor.YELLOW)));
        sender.sendMessage(((ComponentBuilder<C, ComponentLike>)((ComponentBuilder<C, TextComponent.Builder>)Component.text().content("\u25f4 ")).color((TextColor)NamedTextColor.GOLD)).append(((ComponentBuilder<C, ComponentBuilder<?, ?>>)((ComponentBuilder<C, TextComponent.Builder>)Component.text()).color((TextColor)NamedTextColor.GRAY)).append(times.get(0), MSPTCommand.SLASH, times.get(1), MSPTCommand.SLASH, times.get(2), Component.text(", ", NamedTextColor.YELLOW), times.get(3), MSPTCommand.SLASH, times.get(4), MSPTCommand.SLASH, times.get(5), Component.text(", ", NamedTextColor.YELLOW), times.get(6), MSPTCommand.SLASH, times.get(7), MSPTCommand.SLASH, times.get(8))));
        if (UniverseConfig.enableParallelWorldTicking) {
            sender.sendMessage(Component.text());
            sender.sendMessage(((ComponentBuilder<C, ComponentLike>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)Component.text().content("World tick times ")).color((TextColor)NamedTextColor.GOLD)).append(((ComponentBuilder<C, ComponentBuilder<?, ?>>)((ComponentBuilder<C, TextComponent.Builder>)Component.text()).color((TextColor)NamedTextColor.YELLOW)).append(Component.text("("), Component.text("avg", NamedTextColor.GRAY), Component.text("/"), Component.text("min", NamedTextColor.GRAY), Component.text("/"), Component.text("max", NamedTextColor.GRAY), Component.text(")")))).append(Component.text(" from last 5s"), Component.text(",", NamedTextColor.GRAY), Component.text(" 10s"), Component.text(",", NamedTextColor.GRAY), Component.text(" 1m"), Component.text(":", NamedTextColor.YELLOW)));
            final ServerLevel[] levelsArray = server.levelsArray;
            for (int length = levelsArray.length, i = 0; i < length; ++i) {
                final ServerLevel serverLevel = levelsArray[i];
                final List<Component> worldTimes = new ArrayList<Component>();
                worldTimes.addAll(eval(serverLevel.tickTimes5s.getTimes()));
                worldTimes.addAll(eval(serverLevel.tickTimes10s.getTimes()));
                worldTimes.addAll(eval(serverLevel.tickTimes60s.getTimes()));
                sender.sendMessage(((ComponentBuilder<C, ComponentLike>)((ComponentBuilder<C, TextComponent.Builder>)Component.text().content("\u25f4 " + serverLevel.getWorld().getName() + ": ")).color((TextColor)NamedTextColor.GOLD)).append(((ComponentBuilder<C, ComponentBuilder<?, ?>>)((ComponentBuilder<C, TextComponent.Builder>)Component.text()).color((TextColor)NamedTextColor.GRAY)).append(worldTimes.get(0), MSPTCommand.SLASH, worldTimes.get(1), MSPTCommand.SLASH, worldTimes.get(2), Component.text(", ", NamedTextColor.YELLOW), worldTimes.get(3), MSPTCommand.SLASH, worldTimes.get(4), MSPTCommand.SLASH, worldTimes.get(5), Component.text(", ", NamedTextColor.YELLOW), worldTimes.get(6), MSPTCommand.SLASH, worldTimes.get(7), MSPTCommand.SLASH, worldTimes.get(8))));
            }
        }
        return true;
    }
    
    private static List<Component> eval(final long[] times) {
        long min = 2147483647L;
        long max = 0L;
        long total = 0L;
        for (final long value : times) {
            if (value > 0L && value < min) {
                min = value;
            }
            if (value > max) {
                max = value;
            }
            total += value;
        }
        final double avgD = total / (double)times.length * 1.0E-6;
        final double minD = min * 1.0E-6;
        final double maxD = max * 1.0E-6;
        return Arrays.asList(getColor(avgD), getColor(minD), getColor(maxD));
    }
    
    private static List<Component> eval(final TickData tickData) {
        final TickData.TickReportData reportData = tickData.generateTickReport(null, System.nanoTime(), MinecraftServer.getServer().tickRateManager().nanosecondsPerTick());
        final double avgD = (reportData == null) ? 0.0 : (reportData.timePerTickData().segmentAll().average() * 1.0E-6);
        final double minD = (reportData == null) ? 0.0 : (reportData.timePerTickData().segmentAll().least() * 1.0E-6);
        final double maxD = (reportData == null) ? 0.0 : (reportData.timePerTickData().segmentAll().greatest() * 1.0E-6);
        return Arrays.asList(getColor(avgD), getColor(minD), getColor(maxD));
    }
    
    private static Component getColor(final double avg) {
        return Component.text(MSPTCommand.ONE_DECIMAL_PLACES.get().format(avg), (avg >= 50.0) ? NamedTextColor.RED : ((avg >= 40.0) ? NamedTextColor.YELLOW : NamedTextColor.GREEN));
    }
    
    static {
        ONE_DECIMAL_PLACES = ThreadLocal.withInitial(() -> new DecimalFormat("########0.0"));
        SLASH = Component.text("/");
    }
}
