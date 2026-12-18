package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V4296 {
   private static final int VERSION = 4296;

   public static void register() {
      MCTypeRegistry.ENTITY.addConverterForId("minecraft:area_effect_cloud", new DataConverter<MapType, MapType>(4296) {
         public MapType convert(MapType data, long sourceVersion, long toVersion) {
            data.setFloat("potion_duration_scale", 0.25F);
            return null;
         }
      });
   }

   private V4296() {
   }
}
