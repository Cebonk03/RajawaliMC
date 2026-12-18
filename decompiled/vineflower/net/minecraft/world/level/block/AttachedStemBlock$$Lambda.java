package net.minecraft.world.level.block;

import com.mojang.datafixers.util.Function4;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.BlockBehaviour;

// $VF: synthetic class
final class AttachedStemBlock$$Lambda implements Function4 {
   private AttachedStemBlock$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4) {
      return new AttachedStemBlock((ResourceKey<Block>)var1, (ResourceKey<Block>)var2, (ResourceKey<Item>)var3, (BlockBehaviour.Properties)var4);
   }
}
