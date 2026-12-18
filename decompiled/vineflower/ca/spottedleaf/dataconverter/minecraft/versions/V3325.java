package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.minecraft.walkers.generic.DataWalkerTypePaths;
import ca.spottedleaf.dataconverter.minecraft.walkers.itemstack.DataWalkerItems;

public final class V3325 {
   private static final int VERSION = 3325;

   public static void register() {
      MCTypeRegistry.ENTITY.addWalker(3325, "minecraft:item_display", new DataWalkerItems("item"));
      MCTypeRegistry.ENTITY.addWalker(3325, "minecraft:block_display", new DataWalkerTypePaths<>(MCTypeRegistry.BLOCK_STATE, "block_state"));
      MCTypeRegistry.ENTITY.addWalker(3325, "minecraft:text_display", new DataWalkerTypePaths<>(MCTypeRegistry.TEXT_COMPONENT, "text"));
   }

   private V3325() {
   }
}
