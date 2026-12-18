package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.converters.blockname.ConverterAbstractBlockRename;
import ca.spottedleaf.dataconverter.minecraft.converters.itemname.ConverterAbstractItemRename;
import com.google.common.collect.ImmutableMap;
import java.util.HashMap;

public final class V1802 {
   private static final int VERSION = 1802;

   public static void register() {
      ConverterAbstractBlockRename.register(
         1802,
         new HashMap<>(
            ImmutableMap.of(
               "minecraft:stone_slab", "minecraft:smooth_stone_slab", "minecraft:sign", "minecraft:oak_sign", "minecraft:wall_sign", "minecraft:oak_wall_sign"
            )
         )::get
      );
      ConverterAbstractItemRename.register(
         1802, new HashMap<>(ImmutableMap.of("minecraft:stone_slab", "minecraft:smooth_stone_slab", "minecraft:sign", "minecraft:oak_sign"))::get
      );
   }

   private V1802() {
   }
}
