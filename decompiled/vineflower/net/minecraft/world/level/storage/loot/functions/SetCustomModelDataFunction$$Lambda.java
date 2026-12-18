package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.util.Function5;
import java.util.List;
import java.util.Optional;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;

// $VF: synthetic class
final class SetCustomModelDataFunction$$Lambda implements Function5 {
   private SetCustomModelDataFunction$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5) {
      return new SetCustomModelDataFunction(
         (List<LootItemCondition>)var1,
         (Optional<ListOperation.StandAlone<NumberProvider>>)var2,
         (Optional<ListOperation.StandAlone<Boolean>>)var3,
         (Optional<ListOperation.StandAlone<String>>)var4,
         (Optional<ListOperation.StandAlone<NumberProvider>>)var5
      );
   }
}
