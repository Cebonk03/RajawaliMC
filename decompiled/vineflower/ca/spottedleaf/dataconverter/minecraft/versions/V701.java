package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V701 {
   private static final int VERSION = 701;

   public static void register() {
      MCTypeRegistry.ENTITY.addConverterForId("Skeleton", new DataConverter<MapType, MapType>(701) {
         public MapType convert(MapType data, long sourceVersion, long toVersion) {
            int type = data.getInt("SkeletonType");
            data.remove("SkeletonType");
            switch (type) {
               case 1:
                  data.setString("id", "WitherSkeleton");
                  break;
               case 2:
                  data.setString("id", "Stray");
            }

            return null;
         }
      });
   }

   private V701() {
   }
}
