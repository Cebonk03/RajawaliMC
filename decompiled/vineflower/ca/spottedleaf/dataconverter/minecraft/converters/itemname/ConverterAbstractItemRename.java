package ca.spottedleaf.dataconverter.minecraft.converters.itemname;

import ca.spottedleaf.dataconverter.minecraft.converters.helpers.ConverterAbstractStringValueTypeRename;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import java.util.function.Function;

public final class ConverterAbstractItemRename {
   private ConverterAbstractItemRename() {
   }

   public static void register(int version, Function<String, String> renamer) {
      register(version, 0, renamer);
   }

   public static void register(int version, int subVersion, Function<String, String> renamer) {
      ConverterAbstractStringValueTypeRename.register(version, subVersion, MCTypeRegistry.ITEM_NAME, renamer);
   }
}
