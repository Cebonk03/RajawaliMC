package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.converters.blockname.ConverterAbstractBlockRename;
import ca.spottedleaf.dataconverter.minecraft.converters.itemname.ConverterAbstractItemRename;
import com.google.common.collect.ImmutableMap;
import java.util.HashMap;
import java.util.Map;

public final class V1487 {
   private static final int VERSION = 1487;

   public static void register() {
      Map<String, String> remap = new HashMap<>(
         ImmutableMap.of(
            "minecraft:prismarine_bricks_slab", "minecraft:prismarine_brick_slab", "minecraft:prismarine_bricks_stairs", "minecraft:prismarine_brick_stairs"
         )
      );
      ConverterAbstractItemRename.register(1487, remap::get);
      ConverterAbstractBlockRename.register(1487, remap::get);
   }

   private V1487() {
   }
}
