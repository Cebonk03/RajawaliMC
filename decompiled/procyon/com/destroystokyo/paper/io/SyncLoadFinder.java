// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.io;

import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.List;
import java.util.Iterator;
import it.unimi.dsi.fastutil.longs.Long2IntMap;
import com.google.gson.JsonElement;
import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import java.util.Map;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.world.level.ChunkPos;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.world.level.Level;
import java.util.WeakHashMap;

public class SyncLoadFinder
{
    public static final boolean ENABLED;
    private static final WeakHashMap<Level, Object2ObjectOpenHashMap<ThrowableWithEquals, SyncLoadInformation>> SYNC_LOADS;
    
    public static void clear() {
        SyncLoadFinder.SYNC_LOADS.clear();
    }
    
    public static void logSyncLoad(final Level world, final int chunkX, final int chunkZ) {
        if (!SyncLoadFinder.ENABLED) {
            return;
        }
        final ThrowableWithEquals stacktrace = new ThrowableWithEquals(Thread.currentThread().getStackTrace());
        SyncLoadFinder.SYNC_LOADS.compute(world, (keyInMap, map) -> {
            if (map == null) {
                map = new Object2ObjectOpenHashMap<ThrowableWithEquals, Object>();
            }
            map.compute(stacktrace, (keyInMap0, valueInMap) -> {
                if (valueInMap == null) {
                    valueInMap = new SyncLoadInformation();
                }
                final SyncLoadInformation syncLoadInformation;
                ++syncLoadInformation.times;
                valueInMap.coordinateTimes.compute(ChunkPos.asLong(chunkX, chunkZ), (keyInMap1, valueInMap1) -> (valueInMap1 == null) ? 1 : (valueInMap1 + 1));
                return valueInMap;
            });
            return map;
        });
    }
    
    public static JsonObject serialize() {
        final JsonObject ret = new JsonObject();
        final JsonArray worldsData = new JsonArray();
        for (Map.Entry<Level, Object2ObjectOpenHashMap<ThrowableWithEquals, SyncLoadInformation>> entry : SyncLoadFinder.SYNC_LOADS.entrySet()) {
            final Level world = entry.getKey();
            final JsonObject worldData = new JsonObject();
            worldData.addProperty("name", world.getWorld().getName());
            final List<Pair<ThrowableWithEquals, SyncLoadInformation>> data = new ArrayList<Pair<ThrowableWithEquals, SyncLoadInformation>>();
            JsonObject stacktrace = null;
            int times = 0;
            entry.getValue().forEach((stacktrace, times) -> data.add(new Pair(stacktrace, times)));
            data.sort((pair1, pair2) -> Integer.compare(pair2.getSecond().times, pair1.getSecond().times));
            final JsonArray stacktraces = new JsonArray();
            for (Pair<ThrowableWithEquals, SyncLoadInformation> pair : data) {
                stacktrace = new JsonObject();
                stacktrace.addProperty("times", pair.getSecond().times);
                final JsonArray traces = new JsonArray();
                for (final StackTraceElement element : pair.getFirst().stacktrace) {
                    traces.add(String.valueOf(element));
                }
                stacktrace.add("stacktrace", traces);
                final JsonArray coordinates = new JsonArray();
                for (Long2IntMap.Entry coordinate : pair.getSecond().coordinateTimes.long2IntEntrySet()) {
                    final long key = coordinate.getLongKey();
                    times = coordinate.getIntValue();
                    final ChunkPos chunkPos = new ChunkPos(key);
                    coordinates.add("(" + chunkPos.x + "," + chunkPos.z + "): " + times);
                }
                stacktrace.add("coordinates", coordinates);
                stacktraces.add(stacktrace);
            }
            worldData.add("stacktraces", stacktraces);
            worldsData.add(worldData);
        }
        ret.add("worlds", worldsData);
        return ret;
    }
    
    static {
        ENABLED = Boolean.getBoolean("paper.debug-sync-loads");
        SYNC_LOADS = new WeakHashMap<Level, Object2ObjectOpenHashMap<ThrowableWithEquals, SyncLoadInformation>>();
    }
    
    private static final class SyncLoadInformation
    {
        public int times;
        public final Long2IntOpenHashMap coordinateTimes;
        
        private SyncLoadInformation() {
            this.coordinateTimes = new Long2IntOpenHashMap();
        }
    }
    
    static final class ThrowableWithEquals
    {
        private final StackTraceElement[] stacktrace;
        private final int hash;
        
        public ThrowableWithEquals(final StackTraceElement[] stacktrace) {
            this.stacktrace = stacktrace;
            this.hash = hash(stacktrace);
        }
        
        public static int hash(final StackTraceElement[] stacktrace) {
            int hash = 0;
            for (int i = 0; i < stacktrace.length; ++i) {
                hash *= 31;
                hash += stacktrace[i].hashCode();
            }
            return hash;
        }
        
        @Override
        public int hashCode() {
            return this.hash;
        }
        
        @Override
        public boolean equals(final Object obj) {
            if (obj == null || obj.getClass() != this.getClass()) {
                return false;
            }
            final ThrowableWithEquals other = (ThrowableWithEquals)obj;
            final StackTraceElement[] otherStackTrace = other.stacktrace;
            if (this.stacktrace.length != otherStackTrace.length || this.hash != other.hash) {
                return false;
            }
            if (this == obj) {
                return true;
            }
            for (int i = 0; i < this.stacktrace.length; ++i) {
                if (!this.stacktrace[i].equals(otherStackTrace[i])) {
                    return false;
                }
            }
            return true;
        }
    }
}
