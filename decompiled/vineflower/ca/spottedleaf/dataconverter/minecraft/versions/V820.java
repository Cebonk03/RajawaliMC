package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.converters.itemname.ConverterAbstractItemRename;
import com.google.common.collect.ImmutableMap;
import java.util.HashMap;

public final class V820 {
   private static final int VERSION = 820;

   public static void register() {
      ConverterAbstractItemRename.register(820, new HashMap<>(ImmutableMap.of("minecraft:totem", "minecraft:totem_of_undying"))::get);
   }

   private V820() {
   }
}
