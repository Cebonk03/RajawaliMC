package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.types.ObjectType;
import ca.spottedleaf.dataconverter.types.Types;
import com.mojang.datafixers.DataFixUtils;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntIterator;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.util.datafix.PackedBitStorage;

public final class V1496 {
   private static final int VERSION = 1496;
   private static final int[][] DIRECTIONS = new int[][]{{-1, 0, 0}, {1, 0, 0}, {0, -1, 0}, {0, 1, 0}, {0, 0, -1}, {0, 0, 1}};
   private static final Object2IntOpenHashMap<String> LEAVES_TO_ID = new Object2IntOpenHashMap<>();
   private static final Set<String> LOGS = new HashSet<>(
      Arrays.asList(
         "minecraft:acacia_bark",
         "minecraft:birch_bark",
         "minecraft:dark_oak_bark",
         "minecraft:jungle_bark",
         "minecraft:oak_bark",
         "minecraft:spruce_bark",
         "minecraft:acacia_log",
         "minecraft:birch_log",
         "minecraft:dark_oak_log",
         "minecraft:jungle_log",
         "minecraft:oak_log",
         "minecraft:spruce_log",
         "minecraft:stripped_acacia_log",
         "minecraft:stripped_birch_log",
         "minecraft:stripped_dark_oak_log",
         "minecraft:stripped_jungle_log",
         "minecraft:stripped_oak_log",
         "minecraft:stripped_spruce_log"
      )
   );

   public static void register() {
      MCTypeRegistry.CHUNK.addStructureConverter(new DataConverter<MapType, MapType>(1496) {
         public MapType convert(MapType data, long sourceVersion, long toVersion) {
            MapType level = data.getMap("Level");
            if (level == null) {
               return null;
            }

            ListType sectionsNBT = level.getList("Sections", ObjectType.MAP);
            if (sectionsNBT == null) {
               return null;
            }

            int newSides = 0;
            V1496.LeavesSection[] sections = new V1496.LeavesSection[16];
            boolean skippable = true;
            int i = 0;

            for (int len = sectionsNBT.size(); i < len; i++) {
               V1496.LeavesSection section = new V1496.LeavesSection(sectionsNBT.getMap(i));
               sections[section.sectionY] = section;
               skippable &= section.isSkippable();
            }

            if (skippable) {
               return null;
            }

            IntOpenHashSet[] positionsByDistance = new IntOpenHashSet[7];

            for (int ix = 0; ix < positionsByDistance.length; ix++) {
               positionsByDistance[ix] = new IntOpenHashSet();
            }

            for (V1496.LeavesSection section : sections) {
               if (section != null && !section.isSkippable()) {
                  for (int index = 0; index < 4096; index++) {
                     int block = section.getBlock(index);
                     if (section.isLog(block)) {
                        positionsByDistance[0].add(section.getSectionY() << 12 | index);
                     } else if (section.isLeaf(block)) {
                        int x = V1496.getX(index);
                        int z = V1496.getZ(index);
                        newSides |= V1496.getSideMask(x == 0, x == 15, z == 0, z == 15);
                     }
                  }
               }
            }

            for (int distance = 1; distance < 7; distance++) {
               IntOpenHashSet positionsLess = positionsByDistance[distance - 1];
               IntOpenHashSet positionsEqual = positionsByDistance[distance];
               IntIterator iterator = positionsLess.iterator();

               while (iterator.hasNext()) {
                  int position = iterator.nextInt();
                  int fromX = V1496.getX(position);
                  int fromY = V1496.getY(position);
                  int fromZ = V1496.getZ(position);

                  for (int[] direction : V1496.DIRECTIONS) {
                     int toX = fromX + direction[0];
                     int toY = fromY + direction[1];
                     int toZ = fromZ + direction[2];
                     if (toX >= 0 && toX <= 15 && toZ >= 0 && toZ <= 15 && toY >= 0 && toY <= 255) {
                        V1496.LeavesSection toSection = sections[toY >> 4];
                        if (toSection != null && !toSection.isSkippable()) {
                           int sectionLocalIndex = V1496.getIndex(toX, toY & 15, toZ);
                           int toBlock = toSection.getBlock(sectionLocalIndex);
                           if (toSection.isLeaf(toBlock)) {
                              int newDistance = toSection.getDistance(toBlock);
                              if (newDistance > distance) {
                                 toSection.setDistance(sectionLocalIndex, toBlock, distance);
                                 positionsEqual.add(V1496.getIndex(toX, toY, toZ));
                              }
                           }
                        }
                     }
                  }
               }
            }

            int ix = 0;

            for (int len = sectionsNBT.size(); ix < len; ix++) {
               MapType sectionNBT = sectionsNBT.getMap(ix);
               int y = sectionNBT.getInt("Y");
               V1496.LeavesSection section = sections[y];
               section.writeInto(sectionNBT);
            }

            if (newSides != 0) {
               MapType upgradeData = level.getMap("UpgradeData");
               if (upgradeData == null) {
                  level.setMap("UpgradeData", upgradeData = Types.NBT.createEmptyMap());
               }

               upgradeData.setByte("Sides", (byte)(upgradeData.getByte("Sides") | newSides));
            }

            return null;
         }
      });
   }

   public static int getIndex(int x, int y, int z) {
      return y << 8 | z << 4 | x;
   }

   public static int getX(int index) {
      return index & 15;
   }

   public static int getY(int index) {
      return index >> 8 & 0xFF;
   }

   public static int getZ(int index) {
      return index >> 4 & 15;
   }

   public static int getSideMask(boolean noLeft, boolean noRight, boolean noBack, boolean noForward) {
      int ret;
      if (noBack) {
         if (noRight) {
            ret = 2;
         } else if (noLeft) {
            ret = 128;
         } else {
            ret = 1;
         }
      } else if (noForward) {
         if (noLeft) {
            ret = 32;
         } else if (noRight) {
            ret = 8;
         } else {
            ret = 16;
         }
      } else if (noRight) {
         ret = 4;
      } else if (noLeft) {
         ret = 64;
      } else {
         ret = 0;
      }

      return ret;
   }

   private V1496() {
   }

   static {
      LEAVES_TO_ID.put("minecraft:acacia_leaves", 0);
      LEAVES_TO_ID.put("minecraft:birch_leaves", 1);
      LEAVES_TO_ID.put("minecraft:dark_oak_leaves", 2);
      LEAVES_TO_ID.put("minecraft:jungle_leaves", 3);
      LEAVES_TO_ID.put("minecraft:oak_leaves", 4);
      LEAVES_TO_ID.put("minecraft:spruce_leaves", 5);
   }

   public static final class LeavesSection extends V1496.Section {
      private IntOpenHashSet leaveIds;
      private IntOpenHashSet logIds;
      private Int2IntOpenHashMap stateToIdMap;

      public LeavesSection(MapType section) {
         super(section);
      }

      @Override
      protected boolean initSkippable() {
         this.leaveIds = new IntOpenHashSet();
         this.logIds = new IntOpenHashSet();
         this.stateToIdMap = new Int2IntOpenHashMap();
         this.stateToIdMap.defaultReturnValue(-1);

         for (int i = 0; i < super.palette.size(); i++) {
            MapType blockState = super.palette.getMap(i);
            String name = blockState.getString("Name", "");
            if (V1496.LEAVES_TO_ID.containsKey(name)) {
               MapType properties = blockState.getMap("Properties");
               boolean notDecayable = properties != null && "false".equals(properties.getString("decayable"));
               this.leaveIds.add(i);
               this.stateToIdMap.put(this.getStateId(name, notDecayable, 7), i);
               super.palette.setMap(i, this.makeNewLeafTag(name, notDecayable, 7));
            }

            if (V1496.LOGS.contains(name)) {
               this.logIds.add(i);
            }
         }

         return this.leaveIds.isEmpty() && this.logIds.isEmpty();
      }

      private MapType makeNewLeafTag(String name, boolean notDecayable, int distance) {
         MapType properties = Types.NBT.createEmptyMap();
         MapType ret = Types.NBT.createEmptyMap();
         ret.setString("Name", name);
         ret.setMap("Properties", properties);
         properties.setString("persistent", Boolean.toString(notDecayable));
         properties.setString("distance", Integer.toString(distance));
         return ret;
      }

      public boolean isLog(int id) {
         return this.logIds.contains(id);
      }

      public boolean isLeaf(int id) {
         return this.leaveIds.contains(id);
      }

      private int getDistance(int id) {
         return this.isLog(id) ? 0 : Integer.parseInt(super.palette.getMap(id).getMap("Properties").getString("distance"));
      }

      private void setDistance(int index, int id, int distance) {
         MapType state = super.palette.getMap(id);
         String name = state.getString("Name");
         boolean persistent = "true".equals(state.getMap("Properties").getString("persistent"));
         int newState = this.getStateId(name, persistent, distance);
         int newStateId;
         if ((newStateId = this.stateToIdMap.get(newState)) == -1) {
            newStateId = super.palette.size();
            this.leaveIds.add(newStateId);
            this.stateToIdMap.put(newState, newStateId);
            super.palette.addMap(this.makeNewLeafTag(name, persistent, distance));
         }

         if (1 << super.storage.getBits() <= newStateId) {
            PackedBitStorage newStorage = new PackedBitStorage(super.storage.getBits() + 1, 4096);

            for (int i = 0; i < 4096; i++) {
               newStorage.set(i, super.storage.get(i));
            }

            super.storage = newStorage;
         }

         super.storage.set(index, newStateId);
      }
   }

   public abstract static class Section {
      protected final ListType palette;
      protected final int sectionY;
      protected PackedBitStorage storage;

      public Section(MapType section) {
         this.palette = section.getList("Palette", ObjectType.MAP);
         this.sectionY = section.getInt("Y");
         this.readStorage(section);
      }

      protected void readStorage(MapType section) {
         if (this.initSkippable()) {
            this.storage = null;
         } else {
            long[] states = section.getLongs("BlockStates");
            int bits = Math.max(4, DataFixUtils.ceillog2(this.palette.size()));
            this.storage = new PackedBitStorage(bits, 4096, states);
         }
      }

      public void writeInto(MapType section) {
         if (!this.isSkippable()) {
            section.setList("Palette", this.palette);
            section.setLongs("BlockStates", this.storage.getRaw());
         }
      }

      public boolean isSkippable() {
         return this.storage == null;
      }

      public int getBlock(int index) {
         return this.storage.get(index);
      }

      protected int getStateId(String name, boolean persistent, int distance) {
         return V1496.LEAVES_TO_ID.getInt(name) << 5 | (persistent ? 16 : 0) | distance;
      }

      protected int getSectionY() {
         return this.sectionY;
      }

      protected abstract boolean initSkippable();
   }
}
