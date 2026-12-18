package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.minecraft.walkers.generic.DataWalkerTypePaths;
import ca.spottedleaf.dataconverter.minecraft.walkers.itemstack.DataWalkerItems;

public final class V3938 {
   private static final int VERSION = 3938;

   private static void registerArrow(String id) {
      MCTypeRegistry.ENTITY.addWalker(3938, id, new DataWalkerTypePaths<>(MCTypeRegistry.BLOCK_STATE, "inBlockState"));
      MCTypeRegistry.ENTITY.addWalker(3938, id, new DataWalkerItems("item", "weapon"));
   }

   public static void register() {
      registerArrow("minecraft:spectral_arrow");
      registerArrow("minecraft:arrow");
   }

   private V3938() {
   }
}
