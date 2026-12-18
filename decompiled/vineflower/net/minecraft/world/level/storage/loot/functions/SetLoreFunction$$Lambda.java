package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.util.Function4;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

// $VF: synthetic class
final class SetLoreFunction$$Lambda implements Function4 {
   private SetLoreFunction$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4) {
      return new SetLoreFunction((List<LootItemCondition>)var1, (List<Component>)var2, (ListOperation)var3, (Optional<LootContext.EntityTarget>)var4);
   }
}
