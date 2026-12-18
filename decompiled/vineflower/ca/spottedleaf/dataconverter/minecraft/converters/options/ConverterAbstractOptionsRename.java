package ca.spottedleaf.dataconverter.minecraft.converters.options;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.converters.helpers.RenameHelper;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;
import java.util.function.Function;

public final class ConverterAbstractOptionsRename {
   private ConverterAbstractOptionsRename() {
   }

   public static void register(int version, Function<String, String> renamer) {
      register(version, 0, renamer);
   }

   public static void register(int version, int subVersion, final Function<String, String> renamer) {
      MCTypeRegistry.OPTIONS.addStructureConverter(new DataConverter<MapType, MapType>(version, subVersion) {
         public MapType convert(MapType data, long sourceVersion, long toVersion) {
            RenameHelper.renameKeys(data, renamer);
            return null;
         }
      });
   }
}
