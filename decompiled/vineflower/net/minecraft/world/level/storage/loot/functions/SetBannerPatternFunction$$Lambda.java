package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.util.Function3;
import java.util.List;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

// $VF: synthetic class
final class SetBannerPatternFunction$$Lambda implements Function3 {
   private SetBannerPatternFunction$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new SetBannerPatternFunction((List<LootItemCondition>)var1, (BannerPatternLayers)var2, (Boolean)var3);
   }
}
