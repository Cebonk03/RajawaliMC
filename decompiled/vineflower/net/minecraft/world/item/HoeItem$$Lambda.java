package net.minecraft.world.item;

import java.util.function.Consumer;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.state.BlockState;

// $VF: synthetic class
final class HoeItem$$Lambda implements Consumer {
   private final BlockState arg$1;
   private final ItemLike arg$2;

   private HoeItem$$Lambda(BlockState var1, ItemLike var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public void accept(Object var1) {
      HoeItem.lambda$changeIntoStateAndDropItem$2(this.arg$1, this.arg$2, (UseOnContext)var1);
   }
}
