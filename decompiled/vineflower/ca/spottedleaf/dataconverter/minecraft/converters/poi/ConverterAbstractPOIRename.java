package ca.spottedleaf.dataconverter.minecraft.converters.poi;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.types.ObjectType;
import java.util.function.Function;

public final class ConverterAbstractPOIRename {
   private ConverterAbstractPOIRename() {
   }

   public static void register(int version, Function<String, String> renamer) {
      register(version, 0, renamer);
   }

   public static void register(int version, int subVersion, final Function<String, String> renamer) {
      MCTypeRegistry.POI_CHUNK.addStructureConverter(new DataConverter<MapType, MapType>(version, subVersion) {
         public MapType convert(MapType data, long sourceVersion, long toVersion) {
            MapType sections = data.getMap("Sections");
            if (sections == null) {
               return null;
            }

            for (String key : sections.keys()) {
               MapType section = sections.getMap(key);
               ListType records = section.getList("Records", ObjectType.MAP);
               if (records != null) {
                  int i = 0;

                  for (int len = records.size(); i < len; i++) {
                     MapType record = records.getMap(i);
                     String type = record.getString("type");
                     if (type != null) {
                        String converted = renamer.apply(type);
                        if (converted != null) {
                           record.setString("type", converted);
                        }
                     }
                  }
               }
            }

            return null;
         }
      });
   }
}
