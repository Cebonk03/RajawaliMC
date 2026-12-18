package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.minecraft.walkers.generic.WalkerUtils;

public final class V3689 {
   private static final int VERSION = 3689;

   public static void register() {
      MCTypeRegistry.TILE_ENTITY.addWalker(3689, "minecraft:trial_spawner", (data, fromVersion, toVersion) -> {
         WalkerUtils.convertListPath(MCTypeRegistry.ENTITY, data, "spawn_potentials", "data", "entity", fromVersion, toVersion);
         WalkerUtils.convert(MCTypeRegistry.ENTITY, data.getMap("spawn_data"), "entity", fromVersion, toVersion);
         return null;
      });
   }

   private V3689() {
   }
}
