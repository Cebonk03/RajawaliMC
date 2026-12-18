package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.converters.helpers.RenameHelper;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V4173 {
   private static final int VERSION = 4173;

   public static void register() {
      MCTypeRegistry.ENTITY.addStructureConverter(new DataConverter<MapType, MapType>(4173) {
         public MapType convert(MapType data, long sourceVersion, long toVersion) {
            RenameHelper.renameSingle(data, "TNTFuse", "fuse");
            return null;
         }
      });
   }

   private V4173() {
   }
}
