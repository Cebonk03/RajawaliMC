package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;
import com.google.common.collect.ImmutableMap;
import java.util.HashMap;
import java.util.Map;

public final class V2518 {
   private static final int VERSION = 2518;
   private static final Map<String, String> FACING_RENAMES = new HashMap<>(
      ImmutableMap.builder()
         .put("down", "down_south")
         .put("up", "up_north")
         .put("north", "north_up")
         .put("south", "south_up")
         .put("west", "west_up")
         .put("east", "east_up")
         .build()
   );

   public static void register() {
      MCTypeRegistry.TILE_ENTITY.addConverterForId("minecraft:jigsaw", new DataConverter<MapType, MapType>(2518) {
         public MapType convert(MapType data, long sourceVersion, long toVersion) {
            String type = data.getString("attachement_type", "minecraft:empty");
            String pool = data.getString("target_pool", "minecraft:empty");
            data.remove("attachement_type");
            data.remove("target_pool");
            data.setString("name", type);
            data.setString("target", type);
            data.setString("pool", pool);
            return null;
         }
      });
      MCTypeRegistry.BLOCK_STATE.addStructureConverter(new DataConverter<MapType, MapType>(2518) {
         public MapType convert(MapType data, long sourceVersion, long toVersion) {
            if (!"minecraft:jigsaw".equals(data.getString("Name"))) {
               return null;
            }

            MapType properties = data.getMap("Properties");
            if (properties == null) {
               return null;
            }

            String facing = properties.getString("facing", "north");
            properties.remove("facing");
            properties.setString("orientation", V2518.FACING_RENAMES.getOrDefault(facing, facing));
            return null;
         }
      });
   }

   private V2518() {
   }
}
