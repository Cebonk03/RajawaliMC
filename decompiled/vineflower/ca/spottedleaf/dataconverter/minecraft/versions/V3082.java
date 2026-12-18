package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.minecraft.walkers.itemstack.DataWalkerItemLists;

public final class V3082 {
   private static final int VERSION = 3082;

   public static void register() {
      MCTypeRegistry.ENTITY.addWalker(3082, "minecraft:chest_boat", new DataWalkerItemLists("Items"));
   }

   private V3082() {
   }
}
