// 
// Decompiled by Procyon v0.6.0
// 

package co.aikar.timings;

import java.util.Collection;
import org.bukkit.entity.Player;
import java.util.List;
import java.lang.management.ManagementFactory;
import co.aikar.util.MRUMapCache;
import java.util.EnumMap;
import org.jetbrains.annotations.Nullable;
import java.util.Iterator;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Entity;
import org.bukkit.Chunk;
import org.jetbrains.annotations.NotNull;
import co.aikar.util.LoadingMap;
import co.aikar.util.JSONUtil;
import org.bukkit.World;
import com.google.common.base.Function;
import org.bukkit.Bukkit;
import com.google.common.collect.Sets;
import org.bukkit.entity.EntityType;
import org.bukkit.Material;
import java.util.Set;
import java.util.Map;

@Deprecated(forRemoval = true)
public class TimingHistory
{
    public static long lastMinuteTime;
    public static long timedTicks;
    public static long playerTicks;
    public static long entityTicks;
    public static long tileEntityTicks;
    public static long activatedEntityTicks;
    private static int worldIdPool;
    static Map<String, Integer> worldMap;
    private final long endTime;
    private final long startTime;
    private final long totalTicks;
    private final long totalTime;
    private final MinuteReport[] minuteReports;
    private final TimingHistoryEntry[] entries;
    final Set<Material> tileEntityTypeSet;
    final Set<EntityType> entityTypeSet;
    private final Map<Object, Object> worlds;
    
    TimingHistory() {
        this.tileEntityTypeSet = (Set<Material>)Sets.newHashSet();
        this.entityTypeSet = (Set<EntityType>)Sets.newHashSet();
        this.endTime = System.currentTimeMillis() / 1000L;
        this.startTime = TimingsManager.historyStart / 1000L;
        if (TimingHistory.timedTicks % 1200L != 0L || TimingsManager.MINUTE_REPORTS.isEmpty()) {
            (this.minuteReports = TimingsManager.MINUTE_REPORTS.toArray(new MinuteReport[TimingsManager.MINUTE_REPORTS.size() + 1]))[this.minuteReports.length - 1] = new MinuteReport();
        }
        else {
            this.minuteReports = TimingsManager.MINUTE_REPORTS.toArray(new MinuteReport[TimingsManager.MINUTE_REPORTS.size()]);
        }
        long ticks = 0L;
        for (final MinuteReport mp : this.minuteReports) {
            ticks += mp.ticksRecord.timed;
        }
        this.totalTicks = ticks;
        this.totalTime = TimingsManager.FULL_SERVER_TICK.record.getTotalTime();
        this.entries = new TimingHistoryEntry[TimingsManager.HANDLERS.size()];
        int i = 0;
        for (final TimingHandler handler : TimingsManager.HANDLERS) {
            this.entries[i++] = new TimingHistoryEntry(handler);
        }
        this.worlds = JSONUtil.toObjectMapper(Bukkit.getWorlds(), new Function<World, JSONUtil.JSONPair>() {
            @NotNull
            @Override
            public JSONUtil.JSONPair apply(final World world) {
                final Map<RegionData.RegionId, RegionData> regions = LoadingMap.newHashMap(RegionData.LOADER);
                final Chunk[] loadedChunks = world.getLoadedChunks();
                for (int length = loadedChunks.length, i = 0; i < length; ++i) {
                    final Chunk chunk = loadedChunks[i];
                    final RegionData data = regions.get(new RegionData.RegionId(chunk.getX(), chunk.getZ()));
                    final Entity[] entities = chunk.getEntities();
                    for (int length2 = entities.length, j = 0; j < length2; ++j) {
                        final Entity entity = entities[j];
                        if (entity == null) {
                            Bukkit.getLogger().warning("Null entity detected in chunk at position x: " + chunk.getX() + ", z: " + chunk.getZ());
                        }
                        else {
                            data.entityCounts.get(entity.getType()).increment();
                        }
                    }
                    final BlockState[] tileEntities = chunk.getTileEntities(false);
                    for (int length3 = tileEntities.length, k = 0; k < length3; ++k) {
                        final BlockState tileEntity = tileEntities[k];
                        if (tileEntity == null) {
                            Bukkit.getLogger().warning("Null tileentity detected in chunk at position x: " + chunk.getX() + ", z: " + chunk.getZ());
                        }
                        else {
                            data.tileEntityCounts.get(tileEntity.getBlock().getType()).increment();
                        }
                    }
                }
                return JSONUtil.pair(TimingHistory.worldMap.get(world.getName()), JSONUtil.toArrayMapper(regions.values(), new Function<RegionData, Object>() {
                    @NotNull
                    @Override
                    public Object apply(final RegionData input) {
                        return JSONUtil.toArray(input.regionId.x, input.regionId.z, JSONUtil.toObjectMapper(input.entityCounts.entrySet(), new Function<Map.Entry<EntityType, Counter>, JSONUtil.JSONPair>() {
                            @NotNull
                            @Override
                            public JSONUtil.JSONPair apply(final Map.Entry<EntityType, Counter> entry) {
                                TimingHistory.this.entityTypeSet.add(entry.getKey());
                                return JSONUtil.pair(String.valueOf(entry.getKey().ordinal()), entry.getValue().count());
                            }
                        }), JSONUtil.toObjectMapper((Iterable<Map.Entry<Material, Counter>>)input.tileEntityCounts.entrySet(), entry -> {
                            TimingHistory.this.tileEntityTypeSet.add(entry.getKey());
                            return JSONUtil.pair(String.valueOf(entry.getKey().ordinal()), entry.getValue().count());
                        }));
                    }
                }));
            }
        });
    }
    
    static void resetTicks(final boolean fullReset) {
        if (fullReset) {
            TimingHistory.timedTicks = 0L;
        }
        TimingHistory.lastMinuteTime = System.nanoTime();
        TimingHistory.playerTicks = 0L;
        TimingHistory.tileEntityTicks = 0L;
        TimingHistory.entityTicks = 0L;
        TimingHistory.activatedEntityTicks = 0L;
    }
    
    @NotNull
    Object export() {
        return JSONUtil.createObject(JSONUtil.pair("s", this.startTime), JSONUtil.pair("e", this.endTime), JSONUtil.pair("tk", this.totalTicks), JSONUtil.pair("tm", this.totalTime), JSONUtil.pair("w", this.worlds), JSONUtil.pair("h", JSONUtil.toArrayMapper(this.entries, new Function<TimingHistoryEntry, Object>(this) {
            @Nullable
            @Override
            public Object apply(final TimingHistoryEntry entry) {
                final TimingData record = entry.data;
                if (!record.hasData()) {
                    return null;
                }
                return entry.export();
            }
        })), JSONUtil.pair("mp", JSONUtil.toArrayMapper(this.minuteReports, new Function<MinuteReport, Object>(this) {
            @NotNull
            @Override
            public Object apply(final MinuteReport input) {
                return input.export();
            }
        })));
    }
    
    static {
        TimingHistory.worldIdPool = 1;
        TimingHistory.worldMap = LoadingMap.newHashMap((java.util.function.Function<String, Integer>)new Function<String, Integer>() {
            @NotNull
            @Override
            public Integer apply(@Nullable final String input) {
                return TimingHistory.worldIdPool++;
            }
        });
    }
    
    static class RegionData
    {
        final RegionId regionId;
        static Function<RegionId, RegionData> LOADER;
        final Map<EntityType, Counter> entityCounts;
        final Map<Material, Counter> tileEntityCounts;
        
        RegionData(@NotNull final RegionId id) {
            this.entityCounts = MRUMapCache.of((Map<EntityType, Counter>)LoadingMap.of((Map<K, V>)new EnumMap<Object, Object>((Class<K>)EntityType.class), k -> new Counter()));
            this.tileEntityCounts = MRUMapCache.of((Map<Material, Counter>)LoadingMap.of((Map<K, V>)new EnumMap<Object, Object>((Class<K>)Material.class), k -> new Counter()));
            this.regionId = id;
        }
        
        @Override
        public boolean equals(final Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || this.getClass() != o.getClass()) {
                return false;
            }
            final RegionData that = (RegionData)o;
            return this.regionId.equals(that.regionId);
        }
        
        @Override
        public int hashCode() {
            return this.regionId.hashCode();
        }
        
        static {
            RegionData.LOADER = new Function<RegionId, RegionData>() {
                @NotNull
                @Override
                public RegionData apply(@NotNull final RegionId id) {
                    return new RegionData(id);
                }
            };
        }
        
        static class RegionId
        {
            final int x;
            final int z;
            final long regionId;
            
            RegionId(final int x, final int z) {
                this.x = x >> 5 << 5;
                this.z = z >> 5 << 5;
                this.regionId = ((long)this.x << 32) + (this.z >> 5 << 5) + 2147483648L;
            }
            
            @Override
            public boolean equals(final Object o) {
                if (this == o) {
                    return true;
                }
                if (o == null || this.getClass() != o.getClass()) {
                    return false;
                }
                final RegionId regionId1 = (RegionId)o;
                return this.regionId == regionId1.regionId;
            }
            
            @Override
            public int hashCode() {
                return (int)(this.regionId ^ this.regionId >>> 32);
            }
        }
    }
    
    static class MinuteReport
    {
        final long time;
        final TicksRecord ticksRecord;
        final PingRecord pingRecord;
        final TimingData fst;
        final double tps;
        final double usedMemory;
        final double freeMemory;
        final double loadAvg;
        
        MinuteReport() {
            this.time = System.currentTimeMillis() / 1000L;
            this.ticksRecord = new TicksRecord();
            this.pingRecord = new PingRecord();
            this.fst = TimingsManager.FULL_SERVER_TICK.minuteData.clone();
            this.tps = 1.0E9 / (System.nanoTime() - TimingHistory.lastMinuteTime) * this.ticksRecord.timed;
            this.usedMemory = TimingsManager.FULL_SERVER_TICK.avgUsedMemory;
            this.freeMemory = TimingsManager.FULL_SERVER_TICK.avgFreeMemory;
            this.loadAvg = ManagementFactory.getOperatingSystemMXBean().getSystemLoadAverage();
        }
        
        @NotNull
        List<Object> export() {
            return JSONUtil.toArray(this.time, Math.round(this.tps * 100.0) / 100.0, Math.round(this.pingRecord.avg * 100.0) / 100.0, this.fst.export(), JSONUtil.toArray(this.ticksRecord.timed, this.ticksRecord.player, this.ticksRecord.entity, this.ticksRecord.activatedEntity, this.ticksRecord.tileEntity), this.usedMemory, this.freeMemory, this.loadAvg);
        }
    }
    
    private static class TicksRecord
    {
        final long timed;
        final long player;
        final long entity;
        final long tileEntity;
        final long activatedEntity;
        
        TicksRecord() {
            this.timed = TimingHistory.timedTicks - TimingsManager.MINUTE_REPORTS.size() * 1200;
            this.player = TimingHistory.playerTicks;
            this.entity = TimingHistory.entityTicks;
            this.tileEntity = TimingHistory.tileEntityTicks;
            this.activatedEntity = TimingHistory.activatedEntityTicks;
        }
    }
    
    private static class PingRecord
    {
        final double avg;
        
        PingRecord() {
            final Collection<? extends Player> onlinePlayers = Bukkit.getOnlinePlayers();
            int totalPing = 0;
            for (final Player player : onlinePlayers) {
                totalPing += player.spigot().getPing();
            }
            this.avg = (onlinePlayers.isEmpty() ? 0.0 : (totalPing / onlinePlayers.size()));
        }
    }
    
    private static class Counter
    {
        private int count;
        
        private Counter() {
            this.count = 0;
        }
        
        public int increment() {
            return ++this.count;
        }
        
        public int count() {
            return this.count;
        }
    }
}
