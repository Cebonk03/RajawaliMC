/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper.common.command.modules;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.MemoryPoolMXBean;
import java.lang.management.MemoryType;
import java.lang.management.MemoryUsage;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.logging.Level;
import me.lucko.spark.paper.common.SparkPlatform;
import me.lucko.spark.paper.common.activitylog.Activity;
import me.lucko.spark.paper.common.command.Arguments;
import me.lucko.spark.paper.common.command.Command;
import me.lucko.spark.paper.common.command.CommandModule;
import me.lucko.spark.paper.common.command.CommandResponseHandler;
import me.lucko.spark.paper.common.command.sender.CommandSender;
import me.lucko.spark.paper.common.command.tabcomplete.TabCompleter;
import me.lucko.spark.paper.common.monitor.cpu.CpuMonitor;
import me.lucko.spark.paper.common.monitor.disk.DiskUsage;
import me.lucko.spark.paper.common.monitor.net.Direction;
import me.lucko.spark.paper.common.monitor.net.NetworkInterfaceAverages;
import me.lucko.spark.paper.common.monitor.net.NetworkMonitor;
import me.lucko.spark.paper.common.monitor.ping.PingStatistics;
import me.lucko.spark.paper.common.monitor.ping.PingSummary;
import me.lucko.spark.paper.common.monitor.tick.TickStatistics;
import me.lucko.spark.paper.common.platform.SparkMetadata;
import me.lucko.spark.paper.common.sampler.Sampler;
import me.lucko.spark.paper.common.util.FormatUtil;
import me.lucko.spark.paper.common.util.RollingAverage;
import me.lucko.spark.paper.common.util.StatisticFormatter;
import me.lucko.spark.paper.lib.protobuf.AbstractMessageLite;
import me.lucko.spark.paper.proto.SparkProtos;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentBuilder;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;

public class HealthModule
implements CommandModule {
    private static transient /* synthetic */ String dzzhiCgzTA = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public void registerCommands(Consumer<Command> consumer) {
        consumer.accept(Command.builder().aliases("tps", "cpu").executor(HealthModule::tps).tabCompleter(Command.TabCompleter.empty()).build());
        consumer.accept(Command.builder().aliases("ping").argumentUsage("player", "username").executor(HealthModule::ping).tabCompleter((platform, sender, arguments) -> TabCompleter.completeForOpts(arguments, "--player")).build());
        consumer.accept(Command.builder().aliases("healthreport", "health", "ht").argumentUsage("upload", null).argumentUsage("memory", null).argumentUsage("network", null).executor(HealthModule::healthReport).tabCompleter((platform, sender, arguments) -> TabCompleter.completeForOpts(arguments, "--upload", "--memory", "--network")).build());
    }

    private static void tps(SparkPlatform platform, CommandSender sender, CommandResponseHandler resp, Arguments arguments) {
        TickStatistics tickStatistics = platform.getTickStatistics();
        if (tickStatistics != null) {
            resp.replyPrefixed(Component.text("TPS from last 5s, 10s, 1m, 5m, 15m:"));
            resp.replyPrefixed((Component)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)Component.text().content(" ").append((Component)StatisticFormatter.formatTps(tickStatistics.tps5Sec()))).append((Component)Component.text(", "))).append((Component)StatisticFormatter.formatTps(tickStatistics.tps10Sec()))).append((Component)Component.text(", "))).append((Component)StatisticFormatter.formatTps(tickStatistics.tps1Min()))).append((Component)Component.text(", "))).append((Component)StatisticFormatter.formatTps(tickStatistics.tps5Min()))).append((Component)Component.text(", "))).append((Component)StatisticFormatter.formatTps(tickStatistics.tps15Min()))).build());
            resp.replyPrefixed(Component.empty());
            if (tickStatistics.isDurationSupported()) {
                resp.replyPrefixed(Component.text("Tick durations (min/med/95%ile/max ms) from last 10s, 1m:"));
                resp.replyPrefixed((Component)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)Component.text().content(" ").append((Component)StatisticFormatter.formatTickDurations(tickStatistics.duration10Sec()))).append((Component)Component.text(";  "))).append((Component)StatisticFormatter.formatTickDurations(tickStatistics.duration1Min()))).build());
                resp.replyPrefixed(Component.empty());
            }
        }
        resp.replyPrefixed(Component.text("CPU usage from last 10s, 1m, 15m:"));
        resp.replyPrefixed((Component)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)Component.text().content(" ").append((Component)StatisticFormatter.formatCpuUsage(CpuMonitor.systemLoad10SecAvg()))).append((Component)Component.text(", "))).append((Component)StatisticFormatter.formatCpuUsage(CpuMonitor.systemLoad1MinAvg()))).append((Component)Component.text(", "))).append((Component)StatisticFormatter.formatCpuUsage(CpuMonitor.systemLoad15MinAvg()))).append((Component)Component.text("  (system)", (TextColor)NamedTextColor.DARK_GRAY))).build());
        resp.replyPrefixed((Component)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)Component.text().content(" ").append((Component)StatisticFormatter.formatCpuUsage(CpuMonitor.processLoad10SecAvg()))).append((Component)Component.text(", "))).append((Component)StatisticFormatter.formatCpuUsage(CpuMonitor.processLoad1MinAvg()))).append((Component)Component.text(", "))).append((Component)StatisticFormatter.formatCpuUsage(CpuMonitor.processLoad15MinAvg()))).append((Component)Component.text("  (process)", (TextColor)NamedTextColor.DARK_GRAY))).build());
    }

    private static void ping(SparkPlatform platform, CommandSender sender, CommandResponseHandler resp, Arguments arguments) {
        PingStatistics pingStatistics = platform.getPingStatistics();
        if (pingStatistics == null) {
            resp.replyPrefixed(Component.text("Ping data is not available on this platform."));
            return;
        }
        Set<String> players = arguments.stringFlag("player");
        if (!players.isEmpty()) {
            for (String player : players) {
                PingStatistics.PlayerPing playerPing = pingStatistics.query(player);
                if (playerPing == null) {
                    resp.replyPrefixed(Component.text("Ping data is not available for '" + player + "'."));
                    continue;
                }
                resp.replyPrefixed((Component)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)Component.text().content("Player ").append((Component)Component.text(playerPing.name(), (TextColor)NamedTextColor.WHITE))).append((Component)Component.text(" has "))).append((Component)StatisticFormatter.formatPingRtt(playerPing.ping()))).append((Component)Component.text(" ms ping."))).build());
            }
            return;
        }
        PingSummary summary = pingStatistics.currentSummary();
        RollingAverage average = pingStatistics.getPingAverage();
        if (summary.total() == 0 && average.getSamples() == 0) {
            resp.replyPrefixed(Component.text("There is not enough data to show ping averages yet. Please try again later."));
            return;
        }
        resp.replyPrefixed(Component.text("Average Pings (min/med/95%ile/max ms) from now, last 15m:"));
        resp.replyPrefixed((Component)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)Component.text().content(" ").append((Component)StatisticFormatter.formatPingRtts(summary.min(), summary.median(), summary.percentile95th(), summary.max()))).append((Component)Component.text(";  "))).append((Component)StatisticFormatter.formatPingRtts(average.min(), average.median(), average.percentile95th(), average.max()))).build());
    }

    private static void healthReport(SparkPlatform platform, CommandSender sender, CommandResponseHandler resp, Arguments arguments) {
        resp.replyPrefixed(Component.text("Generating server health report..."));
        if (arguments.boolFlag("upload")) {
            HealthModule.uploadHealthReport(platform, sender, resp, arguments);
            return;
        }
        LinkedList<Component> report = new LinkedList<Component>();
        report.add(Component.empty());
        TickStatistics tickStatistics = platform.getTickStatistics();
        if (tickStatistics != null) {
            HealthModule.addTickStats(report, tickStatistics);
        }
        HealthModule.addCpuStats(report);
        MemoryMXBean memoryMXBean = ManagementFactory.getMemoryMXBean();
        HealthModule.addBasicMemoryStats(report, memoryMXBean);
        if (arguments.boolFlag("memory")) {
            HealthModule.addDetailedMemoryStats(report, memoryMXBean);
        }
        HealthModule.addNetworkStats(report, arguments.boolFlag("network"));
        HealthModule.addDiskStats(report);
        resp.reply(report);
    }

    private static void uploadHealthReport(SparkPlatform platform, CommandSender sender, CommandResponseHandler resp, Arguments arguments) {
        SparkProtos.HealthMetadata.Builder metadata = SparkProtos.HealthMetadata.newBuilder();
        SparkMetadata.gather(platform, sender.toData(), platform.getStartupGcStatistics()).writeTo(metadata);
        SparkProtos.HealthData.Builder data = SparkProtos.HealthData.newBuilder().setMetadata(metadata);
        Sampler activeSampler = platform.getSamplerContainer().getActiveSampler();
        if (activeSampler != null) {
            data.putAllTimeWindowStatistics(activeSampler.exportWindowStatistics());
        }
        try {
            String key = platform.getBytebinClient().postContent((AbstractMessageLite<?, ?>)data.build(), "application/x-spark-health").key();
            String url = platform.getViewerUrl() + key;
            resp.broadcastPrefixed(Component.text("Health report:", (TextColor)NamedTextColor.GOLD));
            resp.broadcast((Component)((TextComponent.Builder)((TextComponent.Builder)Component.text().content(url).color(NamedTextColor.GRAY)).clickEvent(ClickEvent.openUrl(url))).build());
            platform.getActivityLog().addToLog(Activity.urlActivity(resp.senderData(), System.currentTimeMillis(), "Health report", url));
        }
        catch (Exception e) {
            resp.broadcastPrefixed(Component.text("An error occurred whilst uploading the data.", (TextColor)NamedTextColor.RED));
            platform.getPlugin().log(Level.SEVERE, "An error occurred whilst uploading data", e);
        }
    }

    private static void addTickStats(List<Component> report, TickStatistics tickStatistics) {
        report.add((Component)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)Component.text().append((Component)Component.text(">", (TextColor)NamedTextColor.DARK_GRAY, TextDecoration.BOLD))).append((Component)Component.space())).append((Component)Component.text("TPS from last 5s, 10s, 1m, 5m, 15m:", (TextColor)NamedTextColor.GOLD))).build());
        report.add((Component)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)Component.text().content("    ").append((Component)StatisticFormatter.formatTps(tickStatistics.tps5Sec()))).append((Component)Component.text(", "))).append((Component)StatisticFormatter.formatTps(tickStatistics.tps10Sec()))).append((Component)Component.text(", "))).append((Component)StatisticFormatter.formatTps(tickStatistics.tps1Min()))).append((Component)Component.text(", "))).append((Component)StatisticFormatter.formatTps(tickStatistics.tps5Min()))).append((Component)Component.text(", "))).append((Component)StatisticFormatter.formatTps(tickStatistics.tps15Min()))).build());
        report.add(Component.empty());
        if (tickStatistics.isDurationSupported()) {
            report.add((Component)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)Component.text().append((Component)Component.text(">", (TextColor)NamedTextColor.DARK_GRAY, TextDecoration.BOLD))).append((Component)Component.space())).append((Component)Component.text("Tick durations (min/med/95%ile/max ms) from last 10s, 1m:", (TextColor)NamedTextColor.GOLD))).build());
            report.add((Component)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)Component.text().content("    ").append((Component)StatisticFormatter.formatTickDurations(tickStatistics.duration10Sec()))).append((Component)Component.text("; "))).append((Component)StatisticFormatter.formatTickDurations(tickStatistics.duration1Min()))).build());
            report.add(Component.empty());
        }
    }

    private static void addCpuStats(List<Component> report) {
        report.add((Component)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)Component.text().append((Component)Component.text(">", (TextColor)NamedTextColor.DARK_GRAY, TextDecoration.BOLD))).append((Component)Component.space())).append((Component)Component.text("CPU usage from last 10s, 1m, 15m:", (TextColor)NamedTextColor.GOLD))).build());
        report.add((Component)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)Component.text().content("    ").append((Component)StatisticFormatter.formatCpuUsage(CpuMonitor.systemLoad10SecAvg()))).append((Component)Component.text(", "))).append((Component)StatisticFormatter.formatCpuUsage(CpuMonitor.systemLoad1MinAvg()))).append((Component)Component.text(", "))).append((Component)StatisticFormatter.formatCpuUsage(CpuMonitor.systemLoad15MinAvg()))).append((Component)Component.text("  (system)", (TextColor)NamedTextColor.DARK_GRAY))).build());
        report.add((Component)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)Component.text().content("    ").append((Component)StatisticFormatter.formatCpuUsage(CpuMonitor.processLoad10SecAvg()))).append((Component)Component.text(", "))).append((Component)StatisticFormatter.formatCpuUsage(CpuMonitor.processLoad1MinAvg()))).append((Component)Component.text(", "))).append((Component)StatisticFormatter.formatCpuUsage(CpuMonitor.processLoad15MinAvg()))).append((Component)Component.text("  (process)", (TextColor)NamedTextColor.DARK_GRAY))).build());
        report.add(Component.empty());
    }

    private static void addBasicMemoryStats(List<Component> report, MemoryMXBean memoryMXBean) {
        MemoryUsage heapUsage = memoryMXBean.getHeapMemoryUsage();
        report.add((Component)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)Component.text().append((Component)Component.text(">", (TextColor)NamedTextColor.DARK_GRAY, TextDecoration.BOLD))).append((Component)Component.space())).append((Component)Component.text("Memory usage:", (TextColor)NamedTextColor.GOLD))).build());
        report.add((Component)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)Component.text().content("    ").append((Component)Component.text(FormatUtil.formatBytes(heapUsage.getUsed()), (TextColor)NamedTextColor.WHITE))).append((Component)Component.space())).append((Component)Component.text("/", (TextColor)NamedTextColor.GRAY))).append((Component)Component.space())).append((Component)Component.text(FormatUtil.formatBytes(heapUsage.getMax()), (TextColor)NamedTextColor.WHITE))).append((Component)Component.text("   "))).append((Component)Component.text("(", (TextColor)NamedTextColor.GRAY))).append((Component)Component.text(FormatUtil.percent(heapUsage.getUsed(), heapUsage.getMax()), (TextColor)NamedTextColor.GREEN))).append((Component)Component.text(")", (TextColor)NamedTextColor.GRAY))).build());
        report.add((Component)((TextComponent.Builder)Component.text().content("    ").append((Component)StatisticFormatter.generateMemoryUsageDiagram(heapUsage, 60))).build());
        report.add(Component.empty());
    }

    private static void addDetailedMemoryStats(List<Component> report, MemoryMXBean memoryMXBean) {
        MemoryUsage nonHeapUsage = memoryMXBean.getNonHeapMemoryUsage();
        report.add((Component)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)Component.text().append((Component)Component.text(">", (TextColor)NamedTextColor.DARK_GRAY, TextDecoration.BOLD))).append((Component)Component.space())).append((Component)Component.text("Non-heap memory usage:", (TextColor)NamedTextColor.GOLD))).build());
        report.add((Component)((TextComponent.Builder)Component.text().content("    ").append((Component)Component.text(FormatUtil.formatBytes(nonHeapUsage.getUsed()), (TextColor)NamedTextColor.WHITE))).build());
        report.add(Component.empty());
        List<MemoryPoolMXBean> memoryPoolMXBeans = ManagementFactory.getMemoryPoolMXBeans();
        for (MemoryPoolMXBean memoryPool : memoryPoolMXBeans) {
            if (memoryPool.getType() != MemoryType.HEAP) continue;
            MemoryUsage usage = memoryPool.getUsage();
            MemoryUsage collectionUsage = memoryPool.getCollectionUsage();
            if (usage.getMax() == -1L) {
                usage = new MemoryUsage(usage.getInit(), usage.getUsed(), usage.getCommitted(), usage.getCommitted());
            }
            report.add((Component)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)Component.text().append((Component)Component.text(">", (TextColor)NamedTextColor.DARK_GRAY, TextDecoration.BOLD))).append((Component)Component.space())).append((Component)Component.text(memoryPool.getName() + " pool usage:", (TextColor)NamedTextColor.GOLD))).build());
            report.add((Component)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)Component.text().content("    ").append((Component)Component.text(FormatUtil.formatBytes(usage.getUsed()), (TextColor)NamedTextColor.WHITE))).append((Component)Component.space())).append((Component)Component.text("/", (TextColor)NamedTextColor.GRAY))).append((Component)Component.space())).append((Component)Component.text(FormatUtil.formatBytes(usage.getMax()), (TextColor)NamedTextColor.WHITE))).append((Component)Component.text("   "))).append((Component)Component.text("(", (TextColor)NamedTextColor.GRAY))).append((Component)Component.text(FormatUtil.percent(usage.getUsed(), usage.getMax()), (TextColor)NamedTextColor.GREEN))).append((Component)Component.text(")", (TextColor)NamedTextColor.GRAY))).build());
            report.add((Component)((TextComponent.Builder)Component.text().content("    ").append((Component)StatisticFormatter.generateMemoryPoolDiagram(usage, collectionUsage, 60))).build());
            if (collectionUsage != null) {
                report.add((Component)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)Component.text().content("     ").append((Component)Component.text("-", (TextColor)NamedTextColor.RED))).append((Component)Component.space())).append((Component)Component.text("Usage at last GC:", (TextColor)NamedTextColor.GRAY))).append((Component)Component.space())).append((Component)Component.text(FormatUtil.formatBytes(collectionUsage.getUsed()), (TextColor)NamedTextColor.WHITE))).build());
            }
            report.add(Component.empty());
        }
    }

    private static void addNetworkStats(List<Component> report, boolean detailed) {
        LinkedList<Object> averagesReport = new LinkedList<Object>();
        for (Map.Entry<String, NetworkInterfaceAverages> ent : NetworkMonitor.systemAverages().entrySet()) {
            String interfaceName = ent.getKey();
            NetworkInterfaceAverages averages = ent.getValue();
            for (Direction direction : Direction.values()) {
                long bytesPerSec = (long)averages.bytesPerSecond(direction).mean();
                long packetsPerSec = (long)averages.packetsPerSecond(direction).mean();
                if (!detailed && bytesPerSec <= 0L && packetsPerSec <= 0L) continue;
                averagesReport.add(((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)Component.text().color(NamedTextColor.GRAY)).content("    ").append(FormatUtil.formatBytes(bytesPerSec, NamedTextColor.GREEN, "/s"))).append((Component)Component.text(" / "))).append((Component)Component.text(String.format(Locale.ENGLISH, "%,d", packetsPerSec), (TextColor)NamedTextColor.WHITE))).append((Component)Component.text(" pps "))).append((ComponentBuilder<?, ?>)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)Component.text().color(NamedTextColor.DARK_GRAY)).append((Component)Component.text('('))).append((Component)Component.text(interfaceName + " " + direction.abbrev(), (TextColor)NamedTextColor.WHITE))).append((Component)Component.text(')')))).build());
            }
        }
        if (!averagesReport.isEmpty()) {
            report.add((Component)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)Component.text().append((Component)Component.text(">", (TextColor)NamedTextColor.DARK_GRAY, TextDecoration.BOLD))).append((Component)Component.space())).append((Component)Component.text("Network usage: (system, last 15m)", (TextColor)NamedTextColor.GOLD))).build());
            report.addAll(averagesReport);
            report.add(Component.empty());
        }
    }

    private static void addDiskStats(List<Component> report) {
        long total = DiskUsage.getTotal();
        long used = DiskUsage.getUsed();
        if (total == 0L || used == 0L) {
            return;
        }
        report.add((Component)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)Component.text().append((Component)Component.text(">", (TextColor)NamedTextColor.DARK_GRAY, TextDecoration.BOLD))).append((Component)Component.space())).append((Component)Component.text("Disk usage:", (TextColor)NamedTextColor.GOLD))).build());
        report.add((Component)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)((TextComponent.Builder)Component.text().content("    ").append((Component)Component.text(FormatUtil.formatBytes(used), (TextColor)NamedTextColor.WHITE))).append((Component)Component.space())).append((Component)Component.text("/", (TextColor)NamedTextColor.GRAY))).append((Component)Component.space())).append((Component)Component.text(FormatUtil.formatBytes(total), (TextColor)NamedTextColor.WHITE))).append((Component)Component.text("   "))).append((Component)Component.text("(", (TextColor)NamedTextColor.GRAY))).append((Component)Component.text(FormatUtil.percent(used, total), (TextColor)NamedTextColor.GREEN))).append((Component)Component.text(")", (TextColor)NamedTextColor.GRAY))).build());
        report.add((Component)((TextComponent.Builder)Component.text().content("    ").append((Component)StatisticFormatter.generateDiskUsageDiagram(used, total, 60))).build());
        report.add(Component.empty());
    }
}

