package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V1953 {
   private static final int VERSION = 1953;

   public static void register() {
      MCTypeRegistry.TILE_ENTITY
         .addConverterForId(
            "minecraft:banner",
            new DataConverter<MapType, MapType>(1953) {
               public MapType convert(MapType data, long sourceVersion, long toVersion) {
                  String name = data.getString("CustomName");
                  if (name != null) {
                     data.setString(
                        "CustomName", name.replace("\"translate\":\"block.minecraft.illager_banner\"", "\"translate\":\"block.minecraft.ominous_banner\"")
                     );
                  }

                  return null;
               }
            }
         );
   }

   private V1953() {
   }
}
