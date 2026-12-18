package org.bukkit.craftbukkit.block.data;

import java.util.function.Consumer;
import net.minecraft.world.level.block.state.BlockState;

// $VF: synthetic class
final class CraftBlockData$$Lambda implements Consumer {
   private CraftBlockData$$Lambda() {
   }

   @Override
   public void accept(Object var1) {
      CraftBlockData.lambda$reloadCache$1((BlockState)var1);
   }
}
