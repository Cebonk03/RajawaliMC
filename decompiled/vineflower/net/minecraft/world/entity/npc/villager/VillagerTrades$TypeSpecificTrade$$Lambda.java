package net.minecraft.world.entity.npc.villager;

import java.util.function.Function;
import net.minecraft.resources.ResourceKey;

// $VF: synthetic class
final class VillagerTrades$TypeSpecificTrade$$Lambda implements Function {
   private final VillagerTrades.ItemListing arg$1;

   private VillagerTrades$TypeSpecificTrade$$Lambda(VillagerTrades.ItemListing var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return VillagerTrades.TypeSpecificTrade.lambda$oneTradeInBiomes$1(this.arg$1, (ResourceKey)var1);
   }
}
