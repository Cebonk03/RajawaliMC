package ca.spottedleaf.dataconverter.minecraft.converters.helpers;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCValueType;
import java.util.function.Function;

public final class ConverterAbstractStringValueTypeRename {
   private ConverterAbstractStringValueTypeRename() {
   }

   public static void register(int version, MCValueType type, Function<String, String> renamer) {
      register(version, 0, type, renamer);
   }

   public static void register(int version, int subVersion, MCValueType type, final Function<String, String> renamer) {
      type.addConverter(new DataConverter<Object, Object>(version, subVersion) {
         @Override
         public Object convert(Object data, long sourceVersion, long toVersion) {
            String ret = data instanceof String ? renamer.apply((String)data) : null;
            return ret == data ? null : ret;
         }
      });
   }
}
