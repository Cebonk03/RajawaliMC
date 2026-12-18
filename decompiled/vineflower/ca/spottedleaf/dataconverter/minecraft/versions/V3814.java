package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.converters.attributes.ConverterAbstractOldAttributesRename;
import java.util.HashMap;
import java.util.Map;

public final class V3814 {
   private static final int VERSION = 3814;

   public static void register() {
      Map<String, String> renames = new HashMap<>(Map.of("minecraft:horse.jump_strength", "minecraft:generic.jump_strength"));
      ConverterAbstractOldAttributesRename.register(3814, renames::get);
   }

   private V3814() {
   }
}
