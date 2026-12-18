package net.minecraft.advancements;

import com.mojang.datafixers.util.Function4;
import java.util.List;
import java.util.Optional;
import net.minecraft.commands.CacheableFunction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.storage.loot.LootTable;

// $VF: synthetic class
final class AdvancementRewards$$Lambda implements Function4 {
   private AdvancementRewards$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4) {
      return new AdvancementRewards((Integer)var1, (List<ResourceKey<LootTable>>)var2, (List<ResourceKey<Recipe<?>>>)var3, (Optional<CacheableFunction>)var4);
   }
}
