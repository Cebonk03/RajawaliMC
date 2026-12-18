// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.platform;

import me.lucko.spark.paper.common.monitor.ping.PingStatistics;
import me.lucko.spark.paper.common.monitor.tick.TickStatistics;
import java.util.Iterator;
import java.util.logging.Level;
import me.lucko.spark.paper.common.platform.world.WorldStatisticsProvider;
import me.lucko.spark.paper.common.platform.world.AsyncWorldInfoProvider;
import java.util.function.Function;
import java.util.UUID;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import me.lucko.spark.paper.common.command.sender.CommandSender;
import java.util.List;
import java.lang.management.MemoryUsage;
import java.lang.management.MemoryType;
import java.lang.management.MemoryPoolMXBean;
import me.lucko.spark.paper.common.monitor.net.NetworkInterfaceAverages;
import java.util.Map;
import java.lang.management.RuntimeMXBean;
import me.lucko.spark.api.statistic.misc.DoubleAverageInfo;
import me.lucko.spark.paper.common.monitor.net.NetworkMonitor;
import me.lucko.spark.paper.common.monitor.memory.GarbageCollectorStatistics;
import me.lucko.spark.paper.common.monitor.disk.DiskUsage;
import me.lucko.spark.paper.common.monitor.memory.MemoryInfo;
import me.lucko.spark.paper.common.monitor.cpu.CpuInfo;
import me.lucko.spark.paper.common.monitor.cpu.CpuMonitor;
import me.lucko.spark.paper.common.monitor.os.OperatingSystemInfo;
import java.lang.management.ManagementFactory;
import me.lucko.spark.paper.proto.SparkProtos;
import me.lucko.spark.paper.common.SparkPlatform;

public class PlatformStatisticsProvider
{
    private final SparkPlatform platform;
    
    public PlatformStatisticsProvider(final SparkPlatform platform) {
        this.platform = platform;
    }
    
    public SparkProtos.SystemStatistics getSystemStatistics() {
        final RuntimeMXBean runtimeBean = ManagementFactory.getRuntimeMXBean();
        final OperatingSystemInfo osInfo = OperatingSystemInfo.poll();
        final String vmArgs = String.join(" ", runtimeBean.getInputArguments());
        final SparkProtos.SystemStatistics.Builder builder = SparkProtos.SystemStatistics.newBuilder().setCpu((SparkProtos.SystemStatistics.Cpu)SparkProtos.SystemStatistics.Cpu.newBuilder().setThreads(Runtime.getRuntime().availableProcessors()).setProcessUsage((SparkProtos.SystemStatistics.Cpu.Usage)SparkProtos.SystemStatistics.Cpu.Usage.newBuilder().setLast1M(CpuMonitor.processLoad1MinAvg()).setLast15M(CpuMonitor.processLoad15MinAvg()).build()).setSystemUsage((SparkProtos.SystemStatistics.Cpu.Usage)SparkProtos.SystemStatistics.Cpu.Usage.newBuilder().setLast1M(CpuMonitor.systemLoad1MinAvg()).setLast15M(CpuMonitor.systemLoad15MinAvg()).build()).setModelName(CpuInfo.queryCpuModel()).build()).setMemory((SparkProtos.SystemStatistics.Memory)SparkProtos.SystemStatistics.Memory.newBuilder().setPhysical((SparkProtos.SystemStatistics.Memory.MemoryPool)SparkProtos.SystemStatistics.Memory.MemoryPool.newBuilder().setUsed(MemoryInfo.getUsedPhysicalMemory()).setTotal(MemoryInfo.getTotalPhysicalMemory()).build()).setSwap((SparkProtos.SystemStatistics.Memory.MemoryPool)SparkProtos.SystemStatistics.Memory.MemoryPool.newBuilder().setUsed(MemoryInfo.getUsedSwap()).setTotal(MemoryInfo.getTotalSwap()).build()).build()).setDisk((SparkProtos.SystemStatistics.Disk)SparkProtos.SystemStatistics.Disk.newBuilder().setTotal(DiskUsage.getTotal()).setUsed(DiskUsage.getUsed()).build()).setOs((SparkProtos.SystemStatistics.Os)SparkProtos.SystemStatistics.Os.newBuilder().setArch(osInfo.arch()).setName(osInfo.name()).setVersion(osInfo.version()).build()).setJava((SparkProtos.SystemStatistics.Java)SparkProtos.SystemStatistics.Java.newBuilder().setVendor(System.getProperty("java.vendor", "unknown")).setVersion(System.getProperty("java.version", "unknown")).setVendorVersion(System.getProperty("java.vendor.version", "unknown")).setVmArgs(PlatformStatisticsProvider.VmArgRedactor.replace(vmArgs)).build()).setJvm((SparkProtos.SystemStatistics.Jvm)SparkProtos.SystemStatistics.Jvm.newBuilder().setName(System.getProperty("java.vm.name", "unknown")).setVendor(System.getProperty("java.vm.vendor", "unknown")).setVersion(System.getProperty("java.vm.version", "unknown")).build());
        final long uptime = runtimeBean.getUptime();
        builder.setUptime(uptime);
        final Map<String, GarbageCollectorStatistics> gcStats = GarbageCollectorStatistics.pollStats();
        gcStats.forEach((name, statistics) -> builder.putGc(name, (SparkProtos.SystemStatistics.Gc)SparkProtos.SystemStatistics.Gc.newBuilder().setTotal(statistics.getCollectionCount()).setAvgTime(statistics.getAverageCollectionTime()).setAvgFrequency((double)statistics.getAverageCollectionFrequency(uptime)).build()));
        final Map<String, NetworkInterfaceAverages> networkInterfaceStats = NetworkMonitor.systemAverages();
        networkInterfaceStats.forEach((name, statistics) -> builder.putNet(name, (SparkProtos.SystemStatistics.NetInterface)SparkProtos.SystemStatistics.NetInterface.newBuilder().setRxBytesPerSecond(rollingAvgProto(statistics.rxBytesPerSecond())).setRxPacketsPerSecond(rollingAvgProto(statistics.rxPacketsPerSecond())).setTxBytesPerSecond(rollingAvgProto(statistics.txBytesPerSecond())).setTxPacketsPerSecond(rollingAvgProto(statistics.txPacketsPerSecond())).build()));
        return (SparkProtos.SystemStatistics)builder.build();
    }
    
    public SparkProtos.PlatformStatistics getPlatformStatistics(final Map<String, GarbageCollectorStatistics> startingGcStatistics, final boolean includeWorldStatistics) {
        final SparkProtos.PlatformStatistics.Builder builder = SparkProtos.PlatformStatistics.newBuilder();
        final SparkProtos.PlatformStatistics.Memory.Builder memory = SparkProtos.PlatformStatistics.Memory.newBuilder().setHeap(memoryUsageProto(ManagementFactory.getMemoryMXBean().getHeapMemoryUsage())).setNonHeap(memoryUsageProto(ManagementFactory.getMemoryMXBean().getNonHeapMemoryUsage()));
        final List<MemoryPoolMXBean> memoryPoolMXBeans = ManagementFactory.getMemoryPoolMXBeans();
        for (final MemoryPoolMXBean memoryPool : memoryPoolMXBeans) {
            if (memoryPool.getType() != MemoryType.HEAP) {
                continue;
            }
            MemoryUsage usage = memoryPool.getUsage();
            final MemoryUsage collectionUsage = memoryPool.getCollectionUsage();
            if (usage.getMax() == -1L) {
                usage = new MemoryUsage(usage.getInit(), usage.getUsed(), usage.getCommitted(), usage.getCommitted());
            }
            memory.addPools((SparkProtos.PlatformStatistics.Memory.MemoryPool)SparkProtos.PlatformStatistics.Memory.MemoryPool.newBuilder().setName(memoryPool.getName()).setUsage(memoryUsageProto(usage)).setCollectionUsage(memoryUsageProto(collectionUsage)).build());
        }
        builder.setMemory((SparkProtos.PlatformStatistics.Memory)memory.build());
        final long uptime = System.currentTimeMillis() - this.platform.getServerNormalOperationStartTime();
        builder.setUptime(uptime);
        if (startingGcStatistics != null) {
            final Map<String, GarbageCollectorStatistics> gcStats = GarbageCollectorStatistics.pollStatsSubtractInitial(startingGcStatistics);
            gcStats.forEach((name, statistics) -> builder.putGc(name, (SparkProtos.PlatformStatistics.Gc)SparkProtos.PlatformStatistics.Gc.newBuilder().setTotal(statistics.getCollectionCount()).setAvgTime(statistics.getAverageCollectionTime()).setAvgFrequency((double)statistics.getAverageCollectionFrequency(uptime)).build()));
        }
        final TickStatistics tickStatistics = this.platform.getTickStatistics();
        if (tickStatistics != null) {
            builder.setTps((SparkProtos.PlatformStatistics.Tps)SparkProtos.PlatformStatistics.Tps.newBuilder().setLast1M(tickStatistics.tps1Min()).setLast5M(tickStatistics.tps5Min()).setLast15M(tickStatistics.tps15Min()).build());
            if (tickStatistics.isDurationSupported()) {
                builder.setMspt((SparkProtos.PlatformStatistics.Mspt)SparkProtos.PlatformStatistics.Mspt.newBuilder().setLast1M(rollingAvgProto(tickStatistics.duration1Min())).setLast5M(rollingAvgProto(tickStatistics.duration5Min())).build());
            }
        }
        final PingStatistics pingStatistics = this.platform.getPingStatistics();
        if (pingStatistics != null && pingStatistics.getPingAverage().getSamples() != 0) {
            builder.setPing((SparkProtos.PlatformStatistics.Ping)SparkProtos.PlatformStatistics.Ping.newBuilder().setLast15M(rollingAvgProto(pingStatistics.getPingAverage())).build());
        }
        final List<CommandSender> senders = this.platform.getPlugin().getCommandSenders().collect((Collector<? super CommandSender, ?, List<CommandSender>>)Collectors.toList());
        final PlatformInfo.Type platformType = this.platform.getPlugin().getPlatformInfo().getType();
        if (platformType == PlatformInfo.Type.SERVER || platformType == PlatformInfo.Type.PROXY) {
            final long playerCount = senders.size() - 1;
            builder.setPlayerCount(playerCount);
        }
        final UUID anyOnlinePlayerUniqueId = senders.stream().filter(CommandSender::isPlayer).map((Function<? super Object, ? extends UUID>)CommandSender::getUniqueId).filter(uniqueId -> uniqueId.version() == 4 || uniqueId.version() == 3).findAny().orElse(null);
        builder.setOnlineMode((anyOnlinePlayerUniqueId == null) ? SparkProtos.PlatformStatistics.OnlineMode.UNKNOWN : ((anyOnlinePlayerUniqueId.version() == 4) ? SparkProtos.PlatformStatistics.OnlineMode.ONLINE : SparkProtos.PlatformStatistics.OnlineMode.OFFLINE));
        if (includeWorldStatistics) {
            try {
                final WorldStatisticsProvider worldStatisticsProvider = new WorldStatisticsProvider(new AsyncWorldInfoProvider(this.platform, this.platform.getPlugin().createWorldInfoProvider()));
                final SparkProtos.WorldStatistics worldStatistics = worldStatisticsProvider.getWorldStatistics();
                if (worldStatistics != null) {
                    builder.setWorld(worldStatistics);
                }
            }
            catch (final Exception e) {
                this.platform.getPlugin().log(Level.WARNING, "Failed to gather world statistics", e);
            }
        }
        return (SparkProtos.PlatformStatistics)builder.build();
    }
    
    public static SparkProtos.RollingAverageValues rollingAvgProto(final DoubleAverageInfo info) {
        return (SparkProtos.RollingAverageValues)SparkProtos.RollingAverageValues.newBuilder().setMean(info.mean()).setMax(info.max()).setMin(info.min()).setMedian(info.median()).setPercentile95(info.percentile95th()).build();
    }
    
    public static SparkProtos.PlatformStatistics.Memory.MemoryUsage memoryUsageProto(final MemoryUsage usage) {
        return (SparkProtos.PlatformStatistics.Memory.MemoryUsage)SparkProtos.PlatformStatistics.Memory.MemoryUsage.newBuilder().setUsed(usage.getUsed()).setCommitted(usage.getCommitted()).setInit(usage.getInit()).setMax(usage.getMax()).build();
    }
}
