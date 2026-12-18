package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.minecraft.walkers.game_event.GameEventListenerWalker;

public final class V3078 {
   private static final int VERSION = 3078;

   public static void register() {
      MCTypeRegistry.TILE_ENTITY.addWalker(3078, "minecraft:sculk_shrieker", new GameEventListenerWalker());
   }

   private V3078() {
   }
}
