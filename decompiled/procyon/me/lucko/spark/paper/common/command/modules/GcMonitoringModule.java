// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.command.modules;

import net.kyori.adventure.text.ComponentBuilder;
import me.lucko.spark.paper.common.command.Arguments;
import me.lucko.spark.paper.common.command.CommandResponseHandler;
import me.lucko.spark.paper.common.command.sender.CommandSender;
import me.lucko.spark.paper.common.SparkPlatform;
import java.util.Iterator;
import java.util.List;
import me.lucko.spark.paper.common.util.FormatUtil;
import java.util.Map;
import me.lucko.spark.paper.common.monitor.memory.GarbageCollectorStatistics;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.TextComponent;
import java.util.LinkedList;
import net.kyori.adventure.text.Component;
import me.lucko.spark.paper.common.command.Command;
import java.util.function.Consumer;
import java.text.DecimalFormat;
import me.lucko.spark.paper.common.command.CommandModule;

public class GcMonitoringModule implements CommandModule
{
    private static final DecimalFormat DF;
    private GcMonitoringModule.ReportingGcMonitor activeGcMonitor;
    
    public GcMonitoringModule() {
        this.activeGcMonitor = null;
    }
    
    @Override
    public void close() {
        if (this.activeGcMonitor != null) {
            this.activeGcMonitor.close();
            this.activeGcMonitor = null;
        }
    }
    
    @Override
    public void registerCommands(final Consumer<Command> consumer) {
        consumer.accept(Command.builder().aliases("gc").executor((platform, sender, resp, arguments) -> {
            resp.replyPrefixed(Component.text("Calculating GC statistics..."));
            final List<Component> report = new LinkedList<Component>();
            report.add(Component.empty());
            report.add(((ComponentBuilder<Component, B>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)Component.text()).append(Component.text(">", NamedTextColor.DARK_GRAY, TextDecoration.BOLD))).append(Component.space())).append(Component.text("Garbage Collector statistics", NamedTextColor.GOLD))).build());
            final long serverUptime = System.currentTimeMillis() - platform.getServerNormalOperationStartTime();
            final Map<String, GarbageCollectorStatistics> collectorStats = GarbageCollectorStatistics.pollStatsSubtractInitial(platform.getStartupGcStatistics());
            collectorStats.entrySet().iterator();
            final Iterator iterator;
            while (iterator.hasNext()) {
                final Map.Entry<String, GarbageCollectorStatistics> collector = iterator.next();
                final String collectorName = collector.getKey();
                final double collectionTime = (double)collector.getValue().getCollectionTime();
                final long collectionCount = collector.getValue().getCollectionCount();
                report.add(Component.empty());
                if (collectionCount == 0L) {
                    report.add(((ComponentBuilder<Component, B>)((ComponentBuilder<C, TextComponent.Builder>)Component.text().content("    ")).append(Component.text(collectorName + " collector:", NamedTextColor.GRAY))).build());
                    report.add(((ComponentBuilder<Component, B>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)Component.text().content("      ")).append(Component.text(0, NamedTextColor.WHITE))).append(Component.text(" collections", NamedTextColor.GRAY))).build());
                }
                else {
                    final double averageCollectionTime = collectionTime / collectionCount;
                    final double averageFrequency = (serverUptime - collectionTime) / collectionCount;
                    report.add(((ComponentBuilder<Component, B>)((ComponentBuilder<C, TextComponent.Builder>)Component.text().content("    ")).append(Component.text(collectorName + " collector:", NamedTextColor.GRAY))).build());
                    report.add(((ComponentBuilder<Component, B>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)Component.text().content("      ")).append(Component.text(GcMonitoringModule.DF.format(averageCollectionTime), NamedTextColor.GOLD))).append(Component.text(" ms avg", NamedTextColor.GRAY))).append(Component.text(", ", NamedTextColor.DARK_GRAY))).append(Component.text(collectionCount, NamedTextColor.WHITE))).append(Component.text(" total collections", NamedTextColor.GRAY))).build());
                    report.add(((ComponentBuilder<Component, B>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)Component.text().content("      ")).append(Component.text(FormatUtil.formatSeconds((long)averageFrequency / 1000L), NamedTextColor.WHITE))).append(Component.text(" avg frequency", NamedTextColor.GRAY))).build());
                }
            }
            if (collectorStats.isEmpty()) {
                resp.replyPrefixed(Component.text("No garbage collectors are reporting data."));
            }
            else {
                resp.reply(report);
            }
            return;
        }).build());
        consumer.accept(Command.builder().aliases("gcmonitor", "gcmonitoring").executor((platform, sender, resp, arguments) -> {
            if (this.activeGcMonitor == null) {
                this.activeGcMonitor = new GcMonitoringModule.ReportingGcMonitor(platform, resp);
                resp.broadcastPrefixed(Component.text("GC monitor enabled."));
            }
            else {
                this.close();
                resp.broadcastPrefixed(Component.text("GC monitor disabled."));
            }
        }).build());
    }
    
    static {
        DF = new DecimalFormat("#.##");
    }
}
