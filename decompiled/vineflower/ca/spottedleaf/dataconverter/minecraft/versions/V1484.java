package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.converters.blockname.ConverterAbstractBlockRename;
import ca.spottedleaf.dataconverter.minecraft.converters.itemname.ConverterAbstractItemRename;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;
import com.google.common.collect.ImmutableMap;
import java.util.HashMap;
import java.util.Map;

public final class V1484 {
   private static final int VERSION = 1484;

   public static void register() {
      Map<String, String> renamed = new HashMap<>(
         ImmutableMap.of("minecraft:sea_grass", "minecraft:seagrass", "minecraft:tall_sea_grass", "minecraft:tall_seagrass")
      );
      ConverterAbstractItemRename.register(1484, renamed::get);
      ConverterAbstractBlockRename.register(1484, renamed::get);
      MCTypeRegistry.CHUNK.addStructureConverter(new DataConverter<MapType, MapType>(1484) {
         public MapType convert(MapType data, long sourceVersion, long toVersion) {
            MapType level = data.getMap("Level");
            if (level == null) {
               return null;
            }

            MapType heightmaps = level.getMap("Heightmaps");
            if (heightmaps == null) {
               return null;
            }

            Object liquid = heightmaps.getGeneric("LIQUID");
            if (liquid != null) {
               heightmaps.remove("LIQUID");
               heightmaps.setGeneric("WORLD_SURFACE_WG", liquid);
            }

            Object solid = heightmaps.getGeneric("SOLID");
            if (solid != null) {
               heightmaps.remove("SOLID");
               heightmaps.setGeneric("OCEAN_FLOOR_WG", solid);
               heightmaps.setGeneric("OCEAN_FLOOR", solid);
            }

            Object light = heightmaps.getGeneric("LIGHT");
            if (light != null) {
               heightmaps.remove("LIGHT");
               heightmaps.setGeneric("LIGHT_BLOCKING", light);
            }

            Object rain = heightmaps.getGeneric("RAIN");
            if (rain != null) {
               heightmaps.remove("RAIN");
               heightmaps.setGeneric("MOTION_BLOCKING", rain);
               heightmaps.setGeneric("MOTION_BLOCKING_NO_LEAVES", rain);
            }

            return null;
         }
      });
   }

   private V1484() {
   }
}
