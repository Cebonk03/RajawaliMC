package net.minecraft.world.level.storage.loot;

import com.mojang.datafixers.util.Function4;
import java.util.List;
import java.util.Optional;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextKeySet;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;

// $VF: synthetic class
final class LootTable$$Lambda implements Function4 {
   private LootTable$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4) {
      return new LootTable((ContextKeySet)var1, (Optional<Identifier>)var2, (List<LootPool>)var3, (List<LootItemFunction>)var4);
   }
}
