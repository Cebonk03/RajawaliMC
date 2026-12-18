package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;
import com.google.common.collect.ImmutableMap;
import java.util.HashMap;
import java.util.Map;

public final class V1911 {
   private static final int VERSION = 1911;
   private static final Map<String, String> CHUNK_STATUS_REMAP = new HashMap<>(
      ImmutableMap.builder()
         .put("structure_references", "empty")
         .put("biomes", "empty")
         .put("base", "surface")
         .put("carved", "carvers")
         .put("liquid_carved", "liquid_carvers")
         .put("decorated", "features")
         .put("lighted", "light")
         .put("mobs_spawned", "spawn")
         .put("finalized", "heightmaps")
         .put("fullchunk", "full")
         .build()
   );

   public static void register() {
      MCTypeRegistry.CHUNK.addStructureConverter(new DataConverter<MapType, MapType>(1911) {
         public MapType convert(MapType data, long sourceVersion, long toVersion) {
            MapType level = data.getMap("Level");
            if (level == null) {
               return null;
            }

            String status = level.getString("Status", "empty");
            level.setString("Status", V1911.CHUNK_STATUS_REMAP.getOrDefault(status, "empty"));
            return null;
         }
      });
   }

   private V1911() {
   }
}
