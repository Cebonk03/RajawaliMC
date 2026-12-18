package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.types.ObjectType;
import ca.spottedleaf.dataconverter.types.Types;
import ca.spottedleaf.dataconverter.util.IntegerUtil;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public final class V2841 {
   private static final int VERSION = 2841;
   private static final Set<String> ALWAYS_WATERLOGGED = new HashSet<>(
      Arrays.asList("minecraft:bubble_column", "minecraft:kelp", "minecraft:kelp_plant", "minecraft:seagrass", "minecraft:tall_seagrass")
   );

   public static void register() {
      MCTypeRegistry.CHUNK.addStructureConverter(new DataConverter<MapType, MapType>(2841) {
         public MapType convert(MapType root, long sourceVersion, long toVersion) {
            MapType level = root.getMap("Level");
            if (level == null) {
               return null;
            }

            MapType liquidTicks = level.getMap("LiquidTicks");
            if (liquidTicks != null) {
               level.remove("LiquidTicks");
               level.setMap("fluid_ticks", liquidTicks);
            }

            Int2ObjectOpenHashMap<V2841.SimplePaletteReader> sectionBlocks = new Int2ObjectOpenHashMap<>();
            ListType sections = level.getList("Sections", ObjectType.MAP);
            int minSection = 0;
            if (sections != null) {
               int i = 0;

               for (int len = sections.size(); i < len; i++) {
                  MapType section = sections.getMap(i);
                  int sectionY = section.getInt("Y");
                  if (sectionY < minSection && section.hasKey("biomes")) {
                     minSection = sectionY;
                  }

                  MapType blockStates = section.getMap("block_states");
                  if (blockStates != null) {
                     sectionBlocks.put(sectionY, new V2841.SimplePaletteReader(section.getList("palette", ObjectType.MAP), section.getLongs("data")));
                  }
               }
            }

            level.setByte("yPos", (byte)minSection);
            if (!level.hasKey("fluid_ticks") && !level.hasKey("TileTicks")) {
               int sectionX = level.getInt("xPos");
               int sectionZ = level.getInt("zPos");
               ListType fluidTicks = level.getList("LiquidsToBeTicked", ObjectType.LIST);
               ListType blockTicks = level.getList("ToBeTicked", ObjectType.LIST);
               level.remove("LiquidsToBeTicked");
               level.remove("ToBeTicked");
               level.setList("fluid_ticks", V2841.migrateTickList(fluidTicks, false, sectionBlocks, sectionX, minSection, sectionZ));
               level.setList("TileTicks", V2841.migrateTickList(blockTicks, true, sectionBlocks, sectionX, minSection, sectionZ));
               return null;
            } else {
               return null;
            }
         }
      });
   }

   public static ListType migrateTickList(
      ListType ticks, boolean blockTicks, Int2ObjectOpenHashMap<V2841.SimplePaletteReader> sectionBlocks, int sectionX, int minSection, int sectionZ
   ) {
      ListType ret = Types.NBT.createEmptyList();
      if (ticks == null) {
         return ret;
      }

      int sectionIndex = 0;

      for (int totalSections = ticks.size(); sectionIndex < totalSections; sectionIndex++) {
         int sectionY = sectionIndex + minSection;
         ListType sectionTicks = ticks.getList(sectionIndex);
         V2841.SimplePaletteReader palette = sectionBlocks.get(sectionY);
         int i = 0;

         for (int len = sectionTicks.size(); i < len; i++) {
            int localIndex = sectionTicks.getShort(i) & '\uffff';
            MapType blockState = palette == null ? null : palette.getState(localIndex);
            String subjectId = blockTicks ? getBlockId(blockState) : getLiquidId(blockState);
            ret.addMap(createNewTick(subjectId, localIndex, sectionX, sectionY, sectionZ));
         }
      }

      return ret;
   }

   public static MapType createNewTick(String subjectId, int localIndex, int sectionX, int sectionY, int sectionZ) {
      int newX = (localIndex & 15) + (sectionX << 4);
      int newZ = (localIndex >> 4 & 15) + (sectionZ << 4);
      int newY = (localIndex >> 8 & 15) + (sectionY << 4);
      MapType ret = Types.NBT.createEmptyMap();
      ret.setString("i", subjectId);
      ret.setInt("x", newX);
      ret.setInt("y", newY);
      ret.setInt("z", newZ);
      ret.setInt("t", 0);
      ret.setInt("p", 0);
      return ret;
   }

   public static String getBlockId(MapType blockState) {
      return blockState == null ? "minecraft:air" : blockState.getString("Name", "minecraft:air");
   }

   private static String getLiquidId(MapType blockState) {
      if (blockState == null) {
         return "minecraft:empty";
      } else {
         String name = blockState.getString("Name");
         if (ALWAYS_WATERLOGGED.contains(name)) {
            return "minecraft:water";
         } else {
            MapType properties = blockState.getMap("Properties");
            if ("minecraft:water".equals(name)) {
               return properties != null && "0".equals(properties.getString("level")) ? "minecraft:water" : "minecraft:flowing_water";
            } else if ("minecraft:lava".equals(name)) {
               return properties != null && "0".equals(properties.getString("level")) ? "minecraft:lava" : "minecraft:flowing_lava";
            } else {
               return properties != null && "true".equals(properties.getString("waterlogged")) ? "minecraft:water" : "minecraft:empty";
            }
         }
      }
   }

   private V2841() {
   }

   public static final class SimplePaletteReader {
      public final ListType palette;
      public final long[] data;
      private final int bitsPerValue;
      private final long mask;
      private final int valuesPerLong;

      public SimplePaletteReader(ListType palette, long[] data) {
         this.palette = palette == null ? null : (palette.size() == 0 ? null : palette);
         this.data = data;
         this.bitsPerValue = Math.max(4, IntegerUtil.ceilLog2(this.palette == null ? 0 : this.palette.size()));
         this.mask = (1L << this.bitsPerValue) - 1L;
         this.valuesPerLong = (int)(64L / this.bitsPerValue);
      }

      public MapType getState(int x, int y, int z) {
         int index = x | z << 4 | y << 8;
         return this.getState(index);
      }

      public MapType getState(int index) {
         ListType palette = this.palette;
         if (palette == null) {
            return null;
         } else {
            int paletteSize = palette.size();
            if (paletteSize == 1) {
               return palette.getMap(0);
            } else {
               int dataIndex = index / this.valuesPerLong;
               int localIndex = index % this.valuesPerLong * this.bitsPerValue;
               long[] data = this.data;
               if (dataIndex >= 0 && dataIndex < data.length) {
                  long value = data[dataIndex];
                  int paletteIndex = (int)(value >>> localIndex & this.mask);
                  return paletteIndex >= 0 && paletteIndex < paletteSize ? palette.getMap(paletteIndex) : null;
               } else {
                  return null;
               }
            }
         }
      }
   }
}
