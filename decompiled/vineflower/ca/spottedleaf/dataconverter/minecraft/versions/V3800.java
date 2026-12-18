package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.converters.itemname.ConverterAbstractItemRename;
import java.util.HashMap;
import java.util.Map;

public final class V3800 {
   private static final int VERSION = 3800;

   public static void register() {
      Map<String, String> renames = new HashMap<>(Map.of("minecraft:scute", "minecraft:turtle_scute"));
      ConverterAbstractItemRename.register(3800, renames::get);
   }

   private V3800() {
   }
}
