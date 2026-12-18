package com.universeprojects.registry.modifiers.stable.impl;

import com.google.common.base.Function;
import net.minecraft.world.level.block.state.BlockState;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

// $VF: synthetic class
final class BlockStateModifier$$Lambda implements Function {
   private BlockStateModifier$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return new CraftBlockData((BlockState)var1);
   }
}
