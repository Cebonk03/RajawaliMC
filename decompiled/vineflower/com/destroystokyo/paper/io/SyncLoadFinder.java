package com.destroystokyo.paper.io;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.longs.Long2IntMap;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;
import java.util.Map.Entry;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

public class SyncLoadFinder {
   public static final boolean ENABLED = Boolean.getBoolean("paper.debug-sync-loads");
   private static final WeakHashMap<Level, Object2ObjectOpenHashMap<SyncLoadFinder.ThrowableWithEquals, SyncLoadFinder.SyncLoadInformation>> SYNC_LOADS = new WeakHashMap<>();

   public static void clear() {
      SYNC_LOADS.clear();
   }

   public static void logSyncLoad(Level world, int chunkX, int chunkZ) {
      if (ENABLED) {
         SyncLoadFinder.ThrowableWithEquals stacktrace = new SyncLoadFinder.ThrowableWithEquals(Thread.currentThread().getStackTrace());
         SYNC_LOADS.compute(world, (keyInMap, map) -> {
            if (map == null) {
               map = new Object2ObjectOpenHashMap<>();
            }

            map.compute(stacktrace, (keyInMap0, valueInMap) -> {
               if (valueInMap == null) {
                  valueInMap = new SyncLoadFinder.SyncLoadInformation();
               }

               valueInMap.times++;
               valueInMap.coordinateTimes.compute(ChunkPos.asLong(chunkX, chunkZ), (keyInMap1, valueInMap1) -> valueInMap1 == null ? 1 : valueInMap1 + 1);
               return (SyncLoadFinder.SyncLoadInformation)valueInMap;
            });
            return map;
         });
      }
   }

   public static JsonObject serialize() {
      JsonObject ret = new JsonObject();
      JsonArray worldsData = new JsonArray();

      for (Entry<Level, Object2ObjectOpenHashMap<SyncLoadFinder.ThrowableWithEquals, SyncLoadFinder.SyncLoadInformation>> entry : SYNC_LOADS.entrySet()) {
         Level world = entry.getKey();
         JsonObject worldData = new JsonObject();
         worldData.addProperty("name", world.getWorld().getName());
         List<Pair<SyncLoadFinder.ThrowableWithEquals, SyncLoadFinder.SyncLoadInformation>> data = new ArrayList<>();
         entry.getValue().forEach((stacktracex, timesx) -> data.add(new Pair<>(stacktracex, timesx)));
         data.sort((pair1, pair2) -> Integer.compare(pair2.getSecond().times, pair1.getSecond().times));
         JsonArray stacktraces = new JsonArray();

         for (Pair<SyncLoadFinder.ThrowableWithEquals, SyncLoadFinder.SyncLoadInformation> pair : data) {
            JsonObject stacktrace = new JsonObject();
            stacktrace.addProperty("times", pair.getSecond().times);
            JsonArray traces = new JsonArray();

            for (StackTraceElement element : pair.getFirst().stacktrace) {
               traces.add(String.valueOf(element));
            }

            stacktrace.add("stacktrace", traces);
            JsonArray coordinates = new JsonArray();

            for (Long2IntMap.Entry coordinate : pair.getSecond().coordinateTimes.long2IntEntrySet()) {
               long key = coordinate.getLongKey();
               int times = coordinate.getIntValue();
               ChunkPos chunkPos = new ChunkPos(key);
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

   private static final class SyncLoadInformation {
      public int times;
      public final Long2IntOpenHashMap coordinateTimes = new Long2IntOpenHashMap();
   }

   static final class ThrowableWithEquals {
      private final StackTraceElement[] stacktrace;
      private final int hash;

      public ThrowableWithEquals(StackTraceElement[] stacktrace) {
         this.stacktrace = stacktrace;
         this.hash = hash(stacktrace);
      }

      public static int hash(StackTraceElement[] stacktrace) {
         int hash = 0;

         for (int i = 0; i < stacktrace.length; i++) {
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
      public boolean equals(Object obj) {
         if (obj != null && obj.getClass() == this.getClass()) {
            SyncLoadFinder.ThrowableWithEquals other = (SyncLoadFinder.ThrowableWithEquals)obj;
            StackTraceElement[] otherStackTrace = other.stacktrace;
            if (this.stacktrace.length == otherStackTrace.length && this.hash == other.hash) {
               if (this == obj) {
                  return true;
               }

               for (int i = 0; i < this.stacktrace.length; i++) {
                  if (!this.stacktrace[i].equals(otherStackTrace[i])) {
                     return false;
                  }
               }

               return true;
            } else {
               return false;
            }
         } else {
            return false;
         }
      }
   }
}
