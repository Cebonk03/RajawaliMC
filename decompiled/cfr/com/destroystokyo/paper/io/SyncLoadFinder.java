/*
 * Decompiled with CFR 0.152.
 */
package com.destroystokyo.paper.io;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.longs.Long2IntMap;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.BiFunction;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

public class SyncLoadFinder {
    public static final boolean ENABLED = Boolean.getBoolean("paper.debug-sync-loads");
    private static final WeakHashMap<Level, Object2ObjectOpenHashMap<ThrowableWithEquals, SyncLoadInformation>> SYNC_LOADS = new WeakHashMap();
    private static transient /* synthetic */ String fucBXpJUKe = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void clear() {
        SYNC_LOADS.clear();
    }

    public static void logSyncLoad(Level world, int chunkX, int chunkZ) {
        if (!ENABLED) {
            return;
        }
        ThrowableWithEquals stacktrace = new ThrowableWithEquals(Thread.currentThread().getStackTrace());
        SYNC_LOADS.compute(world, (keyInMap, map) -> {
            if (map == null) {
                map = new Object2ObjectOpenHashMap<ThrowableWithEquals, SyncLoadInformation>();
            }
            map.compute(stacktrace, (keyInMap0, valueInMap) -> {
                if (valueInMap == null) {
                    valueInMap = new SyncLoadInformation();
                }
                ++valueInMap.times;
                valueInMap.coordinateTimes.compute(ChunkPos.asLong(chunkX, chunkZ), (BiFunction<? super Long, ? super Integer, ? extends Integer>)((BiFunction<Long, Integer, Integer>)(keyInMap1, valueInMap1) -> valueInMap1 == null ? Integer.valueOf(1) : Integer.valueOf(valueInMap1 + 1)));
                return valueInMap;
            });
            return map;
        });
    }

    public static JsonObject serialize() {
        JsonObject ret = new JsonObject();
        JsonArray worldsData = new JsonArray();
        for (Map.Entry<Level, Object2ObjectOpenHashMap<ThrowableWithEquals, SyncLoadInformation>> entry : SYNC_LOADS.entrySet()) {
            Level world = entry.getKey();
            JsonObject worldData = new JsonObject();
            worldData.addProperty("name", world.getWorld().getName());
            ArrayList data = new ArrayList();
            entry.getValue().forEach((stacktrace, times) -> data.add(new Pair<ThrowableWithEquals, SyncLoadInformation>((ThrowableWithEquals)stacktrace, (SyncLoadInformation)times)));
            data.sort((pair1, pair2) -> Integer.compare(((SyncLoadInformation)pair2.getSecond()).times, ((SyncLoadInformation)pair1.getSecond()).times));
            JsonArray stacktraces = new JsonArray();
            for (Pair pair : data) {
                JsonObject stacktrace2 = new JsonObject();
                stacktrace2.addProperty("times", ((SyncLoadInformation)pair.getSecond()).times);
                JsonArray traces = new JsonArray();
                for (StackTraceElement element : ((ThrowableWithEquals)pair.getFirst()).stacktrace) {
                    traces.add(String.valueOf(element));
                }
                stacktrace2.add("stacktrace", traces);
                JsonArray coordinates = new JsonArray();
                for (Long2IntMap.Entry coordinate : ((SyncLoadInformation)pair.getSecond()).coordinateTimes.long2IntEntrySet()) {
                    long key = coordinate.getLongKey();
                    int times2 = coordinate.getIntValue();
                    ChunkPos chunkPos = new ChunkPos(key);
                    coordinates.add("(" + chunkPos.x + "," + chunkPos.z + "): " + times2);
                }
                stacktrace2.add("coordinates", coordinates);
                stacktraces.add(stacktrace2);
            }
            worldData.add("stacktraces", stacktraces);
            worldsData.add(worldData);
        }
        ret.add("worlds", worldsData);
        return ret;
    }

    static final class ThrowableWithEquals {
        private final StackTraceElement[] stacktrace;
        private final int hash;
        private static transient /* synthetic */ String JoBLmvGkOJ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public ThrowableWithEquals(StackTraceElement[] stacktrace) {
            this.stacktrace = stacktrace;
            this.hash = ThrowableWithEquals.hash(stacktrace);
        }

        public static int hash(StackTraceElement[] stacktrace) {
            int hash = 0;
            for (int i = 0; i < stacktrace.length; ++i) {
                hash *= 31;
                hash += stacktrace[i].hashCode();
            }
            return hash;
        }

        public int hashCode() {
            return this.hash;
        }

        public boolean equals(Object obj) {
            if (obj == null || obj.getClass() != this.getClass()) {
                return false;
            }
            ThrowableWithEquals other = (ThrowableWithEquals)obj;
            StackTraceElement[] otherStackTrace = other.stacktrace;
            if (this.stacktrace.length != otherStackTrace.length || this.hash != other.hash) {
                return false;
            }
            if (this == obj) {
                return true;
            }
            for (int i = 0; i < this.stacktrace.length; ++i) {
                if (this.stacktrace[i].equals(otherStackTrace[i])) continue;
                return false;
            }
            return true;
        }
    }

    private static final class SyncLoadInformation {
        public int times;
        public final Long2IntOpenHashMap coordinateTimes = new Long2IntOpenHashMap();
        private static transient /* synthetic */ String VWIHTrAhAr = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        private SyncLoadInformation() {
        }
    }
}

