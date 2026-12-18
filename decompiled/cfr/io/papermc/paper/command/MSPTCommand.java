/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.command;

import ca.spottedleaf.moonrise.common.time.TickData;
import com.universeprojects.config.UniverseConfig;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentBuilder;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(value=NonNull.class)
public final class MSPTCommand
extends Command {
    private static final ThreadLocal<DecimalFormat> ONE_DECIMAL_PLACES = ThreadLocal.withInitial(() -> new DecimalFormat("########0.0"));
    private static final Component SLASH = Component.text("/");
    private static transient /* synthetic */ String WeCdAignrC = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public MSPTCommand(String name) {
        super(name);
        this.description = "View server tick times";
        this.usageMessage = "/mspt";
        this.setPermission("bukkit.command.mspt");
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args, Location location) throws IllegalArgumentException {
        return Collections.emptyList();
    }

    @Override
    public boolean execute(CommandSender sender, String commandLabel, String[] args) {
        if (!this.testPermission(sender)) {
            return true;
        }
        MinecraftServer server = MinecraftServer.getServer();
        ArrayList<Component> times = new ArrayList<Component>();
        times.addAll(MSPTCommand.eval(server.tickTimes5s));
        times.addAll(MSPTCommand.eval(server.tickTimes10s));
        times.addAll(MSPTCommand.eval(server.tickTimes1m));
        sender.sendMessage((ComponentLike)((TextComponent.Builder)((TextComponent.Builder)Component.text().content("Server tick times ").color(NamedTextColor.GOLD)).append((ComponentBuilder<?, ?>)((TextComponent.Builder)Component.text().color(NamedTextColor.YELLOW)).append(Component.text("("), Component.text("avg", (TextColor)NamedTextColor.GRAY), Component.text("/"), Component.text("min", (TextColor)NamedTextColor.GRAY), Component.text("/"), Component.text("max", (TextColor)NamedTextColor.GRAY), Component.text(")")))).append(Component.text(" from last 5s"), Component.text(",", (TextColor)NamedTextColor.GRAY), Component.text(" 10s"), Component.text(",", (TextColor)NamedTextColor.GRAY), Component.text(" 1m"), Component.text(":", (TextColor)NamedTextColor.YELLOW)));
        sender.sendMessage((ComponentLike)((TextComponent.Builder)Component.text().content("\u25f4 ").color(NamedTextColor.GOLD)).append((ComponentBuilder<?, ?>)((TextComponent.Builder)Component.text().color(NamedTextColor.GRAY)).append((Component)times.get(0), SLASH, (Component)times.get(1), SLASH, (Component)times.get(2), Component.text(", ", (TextColor)NamedTextColor.YELLOW), (Component)times.get(3), SLASH, (Component)times.get(4), SLASH, (Component)times.get(5), Component.text(", ", (TextColor)NamedTextColor.YELLOW), (Component)times.get(6), SLASH, (Component)times.get(7), SLASH, (Component)times.get(8))));
        if (UniverseConfig.enableParallelWorldTicking) {
            sender.sendMessage(Component.text());
            sender.sendMessage((ComponentLike)((TextComponent.Builder)((TextComponent.Builder)Component.text().content("World tick times ").color(NamedTextColor.GOLD)).append((ComponentBuilder<?, ?>)((TextComponent.Builder)Component.text().color(NamedTextColor.YELLOW)).append(Component.text("("), Component.text("avg", (TextColor)NamedTextColor.GRAY), Component.text("/"), Component.text("min", (TextColor)NamedTextColor.GRAY), Component.text("/"), Component.text("max", (TextColor)NamedTextColor.GRAY), Component.text(")")))).append(Component.text(" from last 5s"), Component.text(",", (TextColor)NamedTextColor.GRAY), Component.text(" 10s"), Component.text(",", (TextColor)NamedTextColor.GRAY), Component.text(" 1m"), Component.text(":", (TextColor)NamedTextColor.YELLOW)));
            for (ServerLevel serverLevel : server.levelsArray) {
                ArrayList<Component> worldTimes = new ArrayList<Component>();
                worldTimes.addAll(MSPTCommand.eval(serverLevel.tickTimes5s.getTimes()));
                worldTimes.addAll(MSPTCommand.eval(serverLevel.tickTimes10s.getTimes()));
                worldTimes.addAll(MSPTCommand.eval(serverLevel.tickTimes60s.getTimes()));
                sender.sendMessage((ComponentLike)((TextComponent.Builder)Component.text().content("\u25f4 " + serverLevel.getWorld().getName() + ": ").color(NamedTextColor.GOLD)).append((ComponentBuilder<?, ?>)((TextComponent.Builder)Component.text().color(NamedTextColor.GRAY)).append((Component)worldTimes.get(0), SLASH, (Component)worldTimes.get(1), SLASH, (Component)worldTimes.get(2), Component.text(", ", (TextColor)NamedTextColor.YELLOW), (Component)worldTimes.get(3), SLASH, (Component)worldTimes.get(4), SLASH, (Component)worldTimes.get(5), Component.text(", ", (TextColor)NamedTextColor.YELLOW), (Component)worldTimes.get(6), SLASH, (Component)worldTimes.get(7), SLASH, (Component)worldTimes.get(8))));
            }
        }
        return true;
    }

    private static List<Component> eval(long[] times) {
        long min = Integer.MAX_VALUE;
        long max = 0L;
        long total = 0L;
        for (long value : times) {
            if (value > 0L && value < min) {
                min = value;
            }
            if (value > max) {
                max = value;
            }
            total += value;
        }
        double avgD = (double)total / (double)times.length * 1.0E-6;
        double minD = (double)min * 1.0E-6;
        double maxD = (double)max * 1.0E-6;
        return Arrays.asList(MSPTCommand.getColor(avgD), MSPTCommand.getColor(minD), MSPTCommand.getColor(maxD));
    }

    private static List<Component> eval(TickData tickData) {
        TickData.TickReportData reportData = tickData.generateTickReport(null, System.nanoTime(), MinecraftServer.getServer().tickRateManager().nanosecondsPerTick());
        double avgD = reportData == null ? 0.0 : reportData.timePerTickData().segmentAll().average() * 1.0E-6;
        double minD = reportData == null ? 0.0 : reportData.timePerTickData().segmentAll().least() * 1.0E-6;
        double maxD = reportData == null ? 0.0 : reportData.timePerTickData().segmentAll().greatest() * 1.0E-6;
        return Arrays.asList(MSPTCommand.getColor(avgD), MSPTCommand.getColor(minD), MSPTCommand.getColor(maxD));
    }

    private static Component getColor(double avg) {
        return Component.text(ONE_DECIMAL_PLACES.get().format(avg), (TextColor)(avg >= 50.0 ? NamedTextColor.RED : (avg >= 40.0 ? NamedTextColor.YELLOW : NamedTextColor.GREEN)));
    }
}

