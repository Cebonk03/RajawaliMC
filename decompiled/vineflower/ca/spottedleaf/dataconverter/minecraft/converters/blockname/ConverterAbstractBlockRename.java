package ca.spottedleaf.dataconverter.minecraft.converters.blockname;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.converters.helpers.ConverterAbstractStringValueTypeRename;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;
import java.util.function.Function;

public final class ConverterAbstractBlockRename {
   private ConverterAbstractBlockRename() {
   }

   public static void register(int version, Function<String, String> renamer) {
      register(version, 0, renamer);
   }

   public static void register(int version, int subVersion, final Function<String, String> renamer) {
      ConverterAbstractStringValueTypeRename.register(version, subVersion, MCTypeRegistry.BLOCK_NAME, renamer);
      MCTypeRegistry.BLOCK_STATE.addStructureConverter(new DataConverter<MapType, MapType>(version, subVersion) {
         public MapType convert(MapType data, long sourceVersion, long toVersion) {
            String name = data.getString("Name");
            if (name != null) {
               String converted = renamer.apply(name);
               if (converted != null) {
                  data.setString("Name", converted);
               }
            }

            return null;
         }
      });
      MCTypeRegistry.FLAT_BLOCK_STATE.addConverter(new DataConverter<Object, Object>(version, subVersion) {
         @Override
         public Object convert(Object data, long sourceVersion, long toVersion) {
            if (data instanceof String string) {
               if (string.isEmpty()) {
                  return null;
               }

               int nbtStart1 = string.indexOf(91);
               int nbtStart2 = string.indexOf(123);
               int stateNameEnd = string.length();
               if (nbtStart1 > 0) {
                  stateNameEnd = nbtStart1;
               }

               if (nbtStart2 > 0) {
                  stateNameEnd = Math.min(stateNameEnd, nbtStart2);
               }

               String blockStateName = string.substring(0, stateNameEnd);
               String converted = renamer.apply(blockStateName);
               return converted == null ? null : converted.concat(string.substring(stateNameEnd));
            } else {
               return null;
            }
         }
      });
   }
}
