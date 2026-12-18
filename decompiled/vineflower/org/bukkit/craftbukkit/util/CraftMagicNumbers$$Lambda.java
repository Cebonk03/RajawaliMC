package org.bukkit.craftbukkit.util;

import java.util.function.Consumer;
import net.minecraft.world.level.block.Block;
import org.bukkit.Material;

// $VF: synthetic class
final class CraftMagicNumbers$$Lambda implements Consumer {
   private final Material arg$1;

   private CraftMagicNumbers$$Lambda(Material var1) {
      this.arg$1 = var1;
   }

   @Override
   public void accept(Object var1) {
      CraftMagicNumbers.lambda$static$1(this.arg$1, (Block)var1);
   }
}
