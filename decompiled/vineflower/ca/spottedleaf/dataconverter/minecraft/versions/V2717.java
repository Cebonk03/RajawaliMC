package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.converters.blockname.ConverterAbstractBlockRename;
import ca.spottedleaf.dataconverter.minecraft.converters.itemname.ConverterAbstractItemRename;
import com.google.common.collect.ImmutableMap;
import java.util.HashMap;
import java.util.Map;

public final class V2717 {
   private static final int VERSION = 2717;

   public static void register() {
      Map<String, String> rename = new HashMap<>(ImmutableMap.of("minecraft:azalea_leaves_flowers", "minecraft:flowering_azalea_leaves"));
      ConverterAbstractItemRename.register(2717, rename::get);
      ConverterAbstractBlockRename.register(2717, rename::get);
   }

   private V2717() {
   }
}
