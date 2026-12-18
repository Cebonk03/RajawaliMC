package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.types.ObjectType;

public final class V2535 {
   private static final int VERSION = 2535;

   public static void register() {
      MCTypeRegistry.ENTITY.addConverterForId("minecraft:shulker", new DataConverter<MapType, MapType>(2535) {
         public MapType convert(MapType data, long sourceVersion, long toVersion) {
            ListType rotation = data.getList("Rotation", ObjectType.FLOAT);
            if (rotation != null && rotation.size() != 0) {
               rotation.setFloat(0, rotation.getFloat(0) - 180.0F);
               return null;
            } else {
               return null;
            }
         }
      });
   }

   private V2535() {
   }
}
