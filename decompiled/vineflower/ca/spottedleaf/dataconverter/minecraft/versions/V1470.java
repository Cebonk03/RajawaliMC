package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.minecraft.walkers.generic.DataWalkerTypePaths;
import ca.spottedleaf.dataconverter.minecraft.walkers.itemstack.DataWalkerItems;

public final class V1470 {
   private static final int VERSION = 1470;

   public static void register() {
      MCTypeRegistry.ENTITY.addWalker(1470, "minecraft:trident", new DataWalkerTypePaths<>(MCTypeRegistry.BLOCK_STATE, "inBlockState"));
      MCTypeRegistry.ENTITY.addWalker(1470, "minecraft:trident", new DataWalkerItems("Trident"));
   }

   private V1470() {
   }
}
